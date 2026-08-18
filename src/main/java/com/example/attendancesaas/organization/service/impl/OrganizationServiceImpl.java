package com.example.attendancesaas.organization.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.attendancesaas.auth.entity.SysUser;
import com.example.attendancesaas.auth.mapper.SysUserMapper;
import com.example.attendancesaas.common.BizException;
import com.example.attendancesaas.common.ErrorCode;
import com.example.attendancesaas.common.PageResult;
import com.example.attendancesaas.common.TenantContext;
import com.example.attendancesaas.organization.dto.DepartmentCreateRequest;
import com.example.attendancesaas.organization.dto.DepartmentUpdateRequest;
import com.example.attendancesaas.organization.dto.EmployeeCreateRequest;
import com.example.attendancesaas.organization.dto.EmployeeRoleRequest;
import com.example.attendancesaas.organization.dto.EmployeeUpdateRequest;
import com.example.attendancesaas.organization.entity.Department;
import com.example.attendancesaas.organization.mapper.DepartmentMapper;
import com.example.attendancesaas.organization.service.OrganizationService;
import com.example.attendancesaas.organization.vo.DepartmentTreeVO;
import com.example.attendancesaas.organization.vo.EmployeeVO;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 组织管理实现：部门树组装、部门/员工 CRUD、角色与主管关系校验。
 * 所有查询经多租户拦截器自动拼接 tenant_id，写接口由控制器 @PreAuthorize 限定 ADMIN。
 */
@Service
public class OrganizationServiceImpl implements OrganizationService {

    private static final List<String> ROLES = List.of("STAFF", "LEAD", "ADMIN");
    private static final List<String> LEADER_ROLES = List.of("LEAD", "ADMIN");
    private static final List<String> STATUSES = List.of("ACTIVE", "DISABLED");

    private final DepartmentMapper departmentMapper;
    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public OrganizationServiceImpl(DepartmentMapper departmentMapper, SysUserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.departmentMapper = departmentMapper;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    private Long tenantId() {
        Long tid = TenantContext.getTenantId();
        if (tid == null) throw new BizException(ErrorCode.UNAUTHORIZED, "缺失租户上下文");
        return tid;
    }

    // ---------------- 部门树 ----------------

    @Override
    public List<DepartmentTreeVO> departmentTree() {
        List<Department> depts = departmentMapper.selectList(new QueryWrapper<Department>());
        Map<Long, String> userNameMap = userNameMap();
        Map<Long, DepartmentTreeVO> nodeMap = new LinkedHashMap<>();
        for (Department d : depts) {
            DepartmentTreeVO vo = new DepartmentTreeVO();
            vo.setId(d.getId());
            vo.setName(d.getName());
            vo.setParentId(d.getParentId());
            vo.setLeaderId(d.getLeaderId());
            vo.setLeaderName(d.getLeaderId() != null ? userNameMap.get(d.getLeaderId()) : null);
            vo.setChildren(new ArrayList<>());
            nodeMap.put(d.getId(), vo);
        }
        List<DepartmentTreeVO> roots = new ArrayList<>();
        for (DepartmentTreeVO vo : nodeMap.values()) {
            if (vo.getParentId() != null && nodeMap.containsKey(vo.getParentId())) {
                nodeMap.get(vo.getParentId()).getChildren().add(vo);
            } else {
                roots.add(vo);
            }
        }
        return roots;
    }

    // ---------------- 部门 CRUD ----------------

    @Override
    public Long createDepartment(DepartmentCreateRequest req) {
        Long tid = tenantId();
        if (req.getParentId() != null) {
            Department parent = departmentMapper.selectById(req.getParentId());
            if (parent == null || !tid.equals(parent.getTenantId())) {
                throw new BizException(ErrorCode.BAD_REQUEST, "上级部门不存在");
            }
        }
        if (req.getLeaderId() != null) validateLeader(tid, req.getLeaderId());
        Department d = new Department();
        d.setTenantId(tid);
        d.setName(req.getName());
        d.setParentId(req.getParentId());
        d.setLeaderId(req.getLeaderId());
        d.setCreateTime(new Date());
        departmentMapper.insert(d);
        return d.getId();
    }

    @Override
    public void updateDepartment(Long id, DepartmentUpdateRequest req) {
        Long tid = tenantId();
        Department d = departmentMapper.selectById(id);
        if (d == null || !tid.equals(d.getTenantId())) {
            throw new BizException(ErrorCode.NOT_FOUND, "部门不存在");
        }
        if (req.getParentId() != null) {
            if (req.getParentId().equals(id)) {
                throw new BizException(ErrorCode.BAD_REQUEST, "上级部门不能设为自身");
            }
            Department parent = departmentMapper.selectById(req.getParentId());
            if (parent == null || !tid.equals(parent.getTenantId())) {
                throw new BizException(ErrorCode.BAD_REQUEST, "上级部门不存在");
            }
            // 防环：新上级不能是当前部门的后代
            if (isDescendant(req.getParentId(), id)) {
                throw new BizException(ErrorCode.BAD_REQUEST, "不能将部门移动到其下级之下");
            }
        }
        if (req.getLeaderId() != null) validateLeader(tid, req.getLeaderId());
        d.setName(req.getName());
        d.setParentId(req.getParentId());
        d.setLeaderId(req.getLeaderId());
        departmentMapper.updateById(d);
    }

    @Override
    public void deleteDepartment(Long id) {
        Long tid = tenantId();
        Department d = departmentMapper.selectById(id);
        if (d == null || !tid.equals(d.getTenantId())) {
            throw new BizException(ErrorCode.NOT_FOUND, "部门不存在");
        }
        long children = departmentMapper.selectCount(new QueryWrapper<Department>().eq("parent_id", id));
        if (children > 0) throw new BizException(ErrorCode.BAD_REQUEST, "请先删除该部门下的子部门");
        long activeEmp = userMapper.selectCount(new QueryWrapper<SysUser>().eq("dept_id", id).eq("status", "ACTIVE"));
        if (activeEmp > 0) throw new BizException(ErrorCode.BAD_REQUEST, "该部门下仍有在职员工，无法删除");
        departmentMapper.deleteById(id);
    }

    // ---------------- 员工 ----------------

    @Override
    public PageResult<EmployeeVO> listEmployees(Long deptId, String keyword, int page, int size) {
        Page<SysUser> p = new Page<>(Math.max(page, 1), Math.max(size, 1));
        QueryWrapper<SysUser> qw = new QueryWrapper<>();
        if (deptId != null) qw.eq("dept_id", deptId);
        if (StringUtils.hasText(keyword)) {
            qw.and(w -> w.like("name", keyword).or().like("phone", keyword));
        }
        IPage<SysUser> result = userMapper.selectPage(p, qw);
        Map<Long, String> deptNameMap = deptNameMap();
        Map<Long, String> userNameMap = userNameMap();
        List<EmployeeVO> list = result.getRecords().stream()
                .map(u -> toVO(u, deptNameMap, userNameMap))
                .collect(Collectors.toList());
        return PageResult.of(result.getTotal(), result.getCurrent(), result.getSize(), list);
    }

    @Override
    public List<EmployeeVO> leaders() {
        List<SysUser> leaders = userMapper.selectLeaders(tenantId());
        Map<Long, String> deptNameMap = deptNameMap();
        Map<Long, String> userNameMap = userNameMap();
        return leaders.stream().map(u -> toVO(u, deptNameMap, userNameMap)).collect(Collectors.toList());
    }

    @Override
    public Long createEmployee(EmployeeCreateRequest req) {
        Long tid = tenantId();
        if (!ROLES.contains(req.getRole())) throw new BizException(ErrorCode.BAD_REQUEST, "角色取值不合法");
        if (userMapper.selectByTenantAndPhone(tid, req.getPhone()) != null) {
            throw new BizException(ErrorCode.BAD_REQUEST, "该手机号在本企业已存在");
        }
        if (req.getDeptId() != null) {
            Department dept = departmentMapper.selectById(req.getDeptId());
            if (dept == null || !tid.equals(dept.getTenantId())) {
                throw new BizException(ErrorCode.BAD_REQUEST, "部门不存在");
            }
        }
        if (req.getLeaderId() != null) validateLeader(tid, req.getLeaderId());

        SysUser u = new SysUser();
        u.setTenantId(tid);
        u.setName(req.getName());
        u.setPhone(req.getPhone());
        u.setRole(req.getRole());
        u.setDeptId(req.getDeptId());
        u.setLeaderId(req.getLeaderId());
        u.setStatus("ACTIVE");
        String raw = StringUtils.hasText(req.getPassword())
                ? req.getPassword()
                : req.getPhone().substring(req.getPhone().length() - 6);
        u.setPassword(passwordEncoder.encode(raw));
        u.setCreateTime(new Date());
        userMapper.insert(u);
        return u.getId();
    }

    @Override
    public void updateEmployee(Long id, EmployeeUpdateRequest req) {
        Long tid = tenantId();
        SysUser u = userMapper.selectById(id);
        if (u == null || !tid.equals(u.getTenantId())) throw new BizException(ErrorCode.NOT_FOUND, "员工不存在");
        if (!req.getPhone().equals(u.getPhone())) {
            SysUser exist = userMapper.selectByTenantAndPhone(tid, req.getPhone());
            if (exist != null && !exist.getId().equals(id)) {
                throw new BizException(ErrorCode.BAD_REQUEST, "该手机号在本企业已存在");
            }
        }
        if (req.getDeptId() != null) {
            Department dept = departmentMapper.selectById(req.getDeptId());
            if (dept == null || !tid.equals(dept.getTenantId())) throw new BizException(ErrorCode.BAD_REQUEST, "部门不存在");
        }
        if (req.getLeaderId() != null) validateLeader(tid, req.getLeaderId());
        if (req.getRole() != null && !ROLES.contains(req.getRole())) throw new BizException(ErrorCode.BAD_REQUEST, "角色取值不合法");
        if (req.getStatus() != null && !STATUSES.contains(req.getStatus())) throw new BizException(ErrorCode.BAD_REQUEST, "状态取值不合法");

        u.setName(req.getName());
        u.setPhone(req.getPhone());
        u.setDeptId(req.getDeptId());
        u.setLeaderId(req.getLeaderId());
        if (req.getRole() != null) u.setRole(req.getRole());
        if (req.getStatus() != null) u.setStatus(req.getStatus());
        userMapper.updateById(u);
    }

    @Override
    public void changeRole(Long id, EmployeeRoleRequest req) {
        Long tid = tenantId();
        if (!ROLES.contains(req.getRole())) throw new BizException(ErrorCode.BAD_REQUEST, "角色取值不合法");
        SysUser u = userMapper.selectById(id);
        if (u == null || !tid.equals(u.getTenantId())) throw new BizException(ErrorCode.NOT_FOUND, "员工不存在");
        u.setRole(req.getRole());
        userMapper.updateById(u);
    }

    // ---------------- 校验辅助 ----------------

    private void validateLeader(Long tid, Long leaderId) {
        SysUser leader = userMapper.selectById(leaderId);
        if (leader == null || !tid.equals(leader.getTenantId())
                || !LEADER_ROLES.contains(leader.getRole())) {
            throw new BizException(ErrorCode.BAD_REQUEST, "直属主管必须是本企业的主管或管理员");
        }
    }

    /** 判断 nodeId 是否为 ancestorId 的后代（用于部门防环） */
    private boolean isDescendant(Long ancestorId, Long nodeId) {
        Department cur = departmentMapper.selectById(nodeId);
        Set<Long> visited = new HashSet<>();
        while (cur != null && cur.getParentId() != null) {
            if (visited.contains(cur.getId())) break; // 防御异常数据中的环
            visited.add(cur.getId());
            if (cur.getParentId().equals(ancestorId)) return true;
            cur = departmentMapper.selectById(cur.getParentId());
        }
        return false;
    }

    private Map<Long, String> userNameMap() {
        List<SysUser> users = userMapper.selectList(new QueryWrapper<SysUser>());
        return users.stream().collect(Collectors.toMap(SysUser::getId, SysUser::getName, (a, b) -> a));
    }

    private Map<Long, String> deptNameMap() {
        List<Department> depts = departmentMapper.selectList(new QueryWrapper<Department>());
        return depts.stream().collect(Collectors.toMap(Department::getId, Department::getName, (a, b) -> a));
    }

    private EmployeeVO toVO(SysUser u, Map<Long, String> deptNameMap, Map<Long, String> userNameMap) {
        EmployeeVO vo = new EmployeeVO();
        vo.setId(u.getId());
        vo.setName(u.getName());
        vo.setPhone(u.getPhone());
        vo.setDeptId(u.getDeptId());
        vo.setDeptName(u.getDeptId() != null ? deptNameMap.get(u.getDeptId()) : null);
        vo.setRole(u.getRole());
        vo.setLeaderId(u.getLeaderId());
        vo.setLeaderName(u.getLeaderId() != null ? userNameMap.get(u.getLeaderId()) : null);
        vo.setStatus(u.getStatus());
        vo.setCreateTime(u.getCreateTime());
        return vo;
    }
}
