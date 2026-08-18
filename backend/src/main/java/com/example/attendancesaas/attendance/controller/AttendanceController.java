package com.example.attendancesaas.attendance.controller;

import com.example.attendancesaas.attendance.service.AttendanceService;
import com.example.attendancesaas.attendance.vo.AttendanceRecordVO;
import com.example.attendancesaas.attendance.vo.AttendanceStatisticsVO;
import com.example.attendancesaas.attendance.vo.TodayAttendanceVO;
import com.example.attendancesaas.common.PageResult;
import com.example.attendancesaas.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Calendar;

/**
 * 考勤接口（FR-ATT-01~04）。打卡归属当前登录用户；记录/统计按角色限定范围。
 * 路径前缀 /api/attendance（context-path 已含 /api）。
 */
@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    /** 上班/下班打卡（同一工作日首次 IN、再次 OUT） */
    @PostMapping("/clock-in")
    public Result<TodayAttendanceVO> clockIn() {
        return Result.success(attendanceService.clockIn());
    }

    /** 当前用户今日打卡状态 */
    @GetMapping("/today")
    public Result<TodayAttendanceVO> today() {
        return Result.success(attendanceService.today());
    }

    /** 打卡记录（?month=yyyy-MM&deptId=&page=&size=） */
    @GetMapping("/records")
    public Result<PageResult<AttendanceRecordVO>> records(
            @RequestParam(required = false) String month,
            @RequestParam(required = false) Long deptId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(attendanceService.listRecords(defaultMonth(month), deptId, page, size));
    }

    /** 月度统计（?month=yyyy-MM&deptId=） */
    @GetMapping("/statistics")
    public Result<AttendanceStatisticsVO> statistics(
            @RequestParam(required = false) String month,
            @RequestParam(required = false) Long deptId) {
        return Result.success(attendanceService.statistics(defaultMonth(month), deptId));
    }

    private String defaultMonth(String month) {
        if (month != null && !month.isBlank()) return month;
        Calendar c = Calendar.getInstance();
        return String.format("%04d-%02d", c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1);
    }
}
