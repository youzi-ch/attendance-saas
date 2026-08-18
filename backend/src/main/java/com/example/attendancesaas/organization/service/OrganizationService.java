package com.example.attendancesaas.organization.service;

import com.example.attendancesaas.common.PageResult;
import com.example.attendancesaas.organization.dto.DepartmentCreateRequest;
import com.example.attendancesaas.organization.dto.DepartmentUpdateRequest;
import com.example.attendancesaas.organization.dto.EmployeeCreateRequest;
import com.example.attendancesaas.organization.dto.EmployeeRoleRequest;
import com.example.attendancesaas.organization.dto.EmployeeUpdateRequest;
import com.example.attendancesaas.organization.vo.DepartmentTreeVO;
import com.example.attendancesaas.organization.vo.EmployeeVO;

import java.util.List;

/**
 * 组织管理：部门树 / 员工 / 角色 / 主管关系（FR-ORG-02~05）。
 */
public interface OrganizationService {

    /** 当前租户部门树 */
    List<DepartmentTreeVO> departmentTree();

    /** 新建部门（ADMIN） */
    Long createDepartment(DepartmentCreateRequest request);

    /** 编辑部门（ADMIN） */
    void updateDepartment(Long id, DepartmentUpdateRequest request);

    /** 删除部门（ADMIN，需无子部门且无在职员工） */
    void deleteDepartment(Long id);

    /** 员工分页列表（按部门/关键字筛选） */
    PageResult<EmployeeVO> listEmployees(Long deptId, String keyword, int page, int size);

    /** 直属主管候选（本租户 LEAD/ADMIN，供下拉） */
    List<EmployeeVO> leaders();

    /** 新建员工（ADMIN） */
    Long createEmployee(EmployeeCreateRequest request);

    /** 编辑员工（ADMIN，可禁用/启用、调整角色） */
    void updateEmployee(Long id, EmployeeUpdateRequest request);

    /** 调整角色（ADMIN） */
    void changeRole(Long id, EmployeeRoleRequest request);
}
