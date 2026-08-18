package com.example.attendancesaas.attendance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.attendancesaas.attendance.entity.AttendanceRecord;
import com.example.attendancesaas.attendance.mapper.AttendanceRecordMapper;
import com.example.attendancesaas.attendance.service.AttendanceService;
import com.example.attendancesaas.attendance.vo.AttendanceRecordVO;
import com.example.attendancesaas.attendance.vo.AttendanceStatisticsVO;
import com.example.attendancesaas.attendance.vo.TodayAttendanceVO;
import com.example.attendancesaas.auth.entity.SysUser;
import com.example.attendancesaas.auth.mapper.SysUserMapper;
import com.example.attendancesaas.common.BizException;
import com.example.attendancesaas.common.ErrorCode;
import com.example.attendancesaas.common.PageResult;
import com.example.attendancesaas.common.TenantContext;
import com.example.attendancesaas.organization.entity.Department;
import com.example.attendancesaas.organization.mapper.DepartmentMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 考勤实现：打卡状态判定（固定班次，可配置）、记录查询、月度统计。
 * 所有查询经多租户拦截器自动拼接 tenant_id。
 */
@Service
public class AttendanceServiceImpl implements AttendanceService {

    private static final DateTimeFormatter F_DATE = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter F_DATETIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final AttendanceRecordMapper attendanceMapper;
    private final SysUserMapper userMapper;
    private final DepartmentMapper departmentMapper;

    @Value("${attendance.shift.start:09:00}")
    private String shiftStart;
    @Value("${attendance.shift.end:18:00}")
    private String shiftEnd;

    public AttendanceServiceImpl(AttendanceRecordMapper attendanceMapper, SysUserMapper userMapper, DepartmentMapper departmentMapper) {
        this.attendanceMapper = attendanceMapper;
        this.userMapper = userMapper;
        this.departmentMapper = departmentMapper;
    }

    // ---------------- 打卡 ----------------

    @Override
    public TodayAttendanceVO clockIn() {
        Long uid = currentUserId();
        Long tid = tenantId();
        LocalDate today = LocalDate.now();
        AttendanceRecord rec = attendanceMapper.selectOne(
                new QueryWrapper<AttendanceRecord>().eq("user_id", uid).eq("date", today));
        LocalDateTime now = LocalDateTime.now();

        if (rec == null) {
            rec = new AttendanceRecord();
            rec.setTenantId(tid);
            rec.setUserId(uid);
            rec.setDate(today);
            rec.setClockIn(now);
            rec.setStatus(determineStatus(now, null));
            rec.setCreateTime(now);
            attendanceMapper.insert(rec);
            return toTodayVO(rec, "IN");
        }
        if (rec.getClockOut() == null) {
            rec.setClockOut(now);
            rec.setStatus(determineStatus(rec.getClockIn(), now));
            attendanceMapper.updateById(rec);
            return toTodayVO(rec, "OUT");
        }
        // 今日已完成上下班打卡，不新增/不覆盖
        return toTodayVO(rec, "DONE");
    }

    @Override
    public TodayAttendanceVO today() {
        Long uid = currentUserId();
        LocalDate today = LocalDate.now();
        AttendanceRecord rec = attendanceMapper.selectOne(
                new QueryWrapper<AttendanceRecord>().eq("user_id", uid).eq("date", today));
        if (rec == null) {
            TodayAttendanceVO vo = new TodayAttendanceVO();
            vo.setDate(today.format(F_DATE));
            vo.setClockedIn(false);
            vo.setClockedOut(false);
            return vo;
        }
        return toTodayVO(rec, null);
    }

    // ---------------- 记录 ----------------

    @Override
    public PageResult<AttendanceRecordVO> listRecords(String month, Long deptId, int page, int size) {
        List<Long> userIds = resolveScope(deptId);
        if (userIds.isEmpty()) {
            return PageResult.of(0, Math.max(page, 1), Math.max(size, 1), new ArrayList<>());
        }
        Page<AttendanceRecord> p = new Page<>(Math.max(page, 1), Math.max(size, 1));
        QueryWrapper<AttendanceRecord> qw = new QueryWrapper<AttendanceRecord>()
                .in("user_id", userIds)
                .like("date", month + "%")
                .orderByDesc("date");
        IPage<AttendanceRecord> result = attendanceMapper.selectPage(p, qw);

        Map<Long, String> nameMap = userNameMap(userIds);
        List<AttendanceRecordVO> list = result.getRecords().stream()
                .map(r -> toRecordVO(r, nameMap.get(r.getUserId())))
                .collect(Collectors.toList());
        return PageResult.of(result.getTotal(), result.getCurrent(), result.getSize(), list);
    }

    // ---------------- 统计 ----------------

    @Override
    public AttendanceStatisticsVO statistics(String month, Long deptId) {
        List<Long> userIds = resolveScope(deptId);
        AttendanceStatisticsVO vo = new AttendanceStatisticsVO();
        if (userIds.isEmpty()) return vo;

        List<AttendanceRecord> records = attendanceMapper.selectList(
                new QueryWrapper<AttendanceRecord>().in("user_id", userIds).like("date", month + "%"));

        long normal = 0, late = 0, early = 0, absent = 0;
        double totalHours = 0;
        int hoursCount = 0;
        for (AttendanceRecord r : records) {
            switch (Objects.toString(r.getStatus(), "")) {
                case "NORMAL" -> normal++;
                case "LATE" -> late++;
                case "EARLY" -> early++;
                case "ABSENT" -> absent++;
            }
            if (r.getClockIn() != null && r.getClockOut() != null) {
                totalHours += Duration.between(r.getClockIn(), r.getClockOut()).toMinutes() / 60.0;
                hoursCount++;
            }
        }
        long total = (long) records.size();
        vo.setTotalDays(total);
        vo.setNormalCount(normal);
        vo.setLateCount(late);
        vo.setEarlyCount(early);
        vo.setAbsentCount(absent);
        vo.setAvgWorkHours(hoursCount == 0 ? 0 : round2(totalHours / hoursCount));
        vo.setAttendanceRate(total == 0 ? 0 : round2((normal + late + early) * 100.0 / total));
        return vo;
    }

    // ---------------- 范围解析（权限/隔离） ----------------

    /**
     * 根据当前角色与可选 deptId 解析可见的用户集合：
     * - STAFF：仅自己（忽略 deptId）
     * - LEAD：指定 deptId 校验后取该部门；否则取自己所在部门
     * - ADMIN：指定 deptId 校验后取该部门；否则全租户
     */
    private List<Long> resolveScope(Long deptId) {
        String role = currentRole();
        SysUser me = userMapper.selectById(currentUserId());

        if (deptId != null) {
            Department dept = departmentMapper.selectById(deptId);
            if (dept == null || !tenantId().equals(dept.getTenantId())) {
                throw new BizException(ErrorCode.NOT_FOUND, "部门不存在");
            }
            if ("STAFF".equals(role)) {
                // 员工无权查看他人，仅限自己
                return List.of(currentUserId());
            }
            return userIdsByDept(deptId);
        }

        if ("STAFF".equals(role)) return List.of(currentUserId());
        if ("LEAD".equals(role)) {
            Long myDept = me != null ? me.getDeptId() : null;
            return myDept != null ? userIdsByDept(myDept) : new ArrayList<>();
        }
        // ADMIN：全租户
        return userMapper.selectList(new QueryWrapper<SysUser>()).stream()
                .map(SysUser::getId).collect(Collectors.toList());
    }

    private List<Long> userIdsByDept(Long deptId) {
        return userMapper.selectList(new QueryWrapper<SysUser>().eq("dept_id", deptId)).stream()
                .map(SysUser::getId).collect(Collectors.toList());
    }

    // ---------------- 辅助 ----------------

    /** 状态判定：迟到优先于早退；缺两段为 ABSENT（正常流程不会出现） */
    private String determineStatus(LocalDateTime clockIn, LocalDateTime clockOut) {
        LocalTime start = LocalTime.parse(shiftStart);
        LocalTime end = LocalTime.parse(shiftEnd);
        boolean late = clockIn != null && clockIn.toLocalTime().isAfter(start);
        boolean early = clockOut != null && clockOut.toLocalTime().isBefore(end);
        if (clockIn == null && clockOut == null) return "ABSENT";
        if (late) return "LATE";
        if (early) return "EARLY";
        return "NORMAL";
    }

    private TodayAttendanceVO toTodayVO(AttendanceRecord r, String type) {
        TodayAttendanceVO vo = new TodayAttendanceVO();
        vo.setDate(r.getDate().format(F_DATE));
        vo.setClockIn(r.getClockIn() != null ? r.getClockIn().format(F_DATETIME) : null);
        vo.setClockOut(r.getClockOut() != null ? r.getClockOut().format(F_DATETIME) : null);
        vo.setStatus(r.getStatus());
        vo.setClockedIn(r.getClockIn() != null);
        vo.setClockedOut(r.getClockOut() != null);
        vo.setType(type);
        return vo;
    }

    private AttendanceRecordVO toRecordVO(AttendanceRecord r, String userName) {
        AttendanceRecordVO vo = new AttendanceRecordVO();
        vo.setId(r.getId());
        vo.setDate(r.getDate().format(F_DATE));
        vo.setClockIn(r.getClockIn() != null ? r.getClockIn().format(F_DATETIME) : null);
        vo.setClockOut(r.getClockOut() != null ? r.getClockOut().format(F_DATETIME) : null);
        vo.setStatus(r.getStatus());
        vo.setWorkHours(computeWorkHours(r));
        vo.setUserName(userName);
        return vo;
    }

    private Double computeWorkHours(AttendanceRecord r) {
        if (r.getClockIn() == null || r.getClockOut() == null) return null;
        double h = Duration.between(r.getClockIn(), r.getClockOut()).toMinutes() / 60.0;
        return round2(h);
    }

    private Map<Long, String> userNameMap(List<Long> userIds) {
        if (userIds.isEmpty()) return Map.of();
        List<SysUser> users = userMapper.selectList(new QueryWrapper<SysUser>().in("id", userIds));
        return users.stream().collect(Collectors.toMap(SysUser::getId, SysUser::getName, (a, b) -> a));
    }

    private double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    private Long currentUserId() {
        return (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    private String currentRole() {
        return SecurityContextHolder.getContext().getAuthentication().getAuthorities().iterator().next()
                .getAuthority().replace("ROLE_", "");
    }

    private Long tenantId() {
        Long tid = TenantContext.getTenantId();
        if (tid == null) throw new BizException(ErrorCode.UNAUTHORIZED, "缺失租户上下文");
        return tid;
    }
}
