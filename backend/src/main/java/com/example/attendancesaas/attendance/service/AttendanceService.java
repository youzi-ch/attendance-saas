package com.example.attendancesaas.attendance.service;

import com.example.attendancesaas.attendance.vo.AttendanceRecordVO;
import com.example.attendancesaas.attendance.vo.AttendanceStatisticsVO;
import com.example.attendancesaas.attendance.vo.TodayAttendanceVO;
import com.example.attendancesaas.common.PageResult;

import java.util.List;

/**
 * 考勤服务（FR-ATT-01~04）：打卡、状态判定、记录查询、月度统计。
 */
public interface AttendanceService {

    /** 打卡：同一工作日首次为上班(IN)、再次为下班(OUT)、已完成则返回 DONE */
    TodayAttendanceVO clockIn();

    /** 查询当前用户今日打卡状态 */
    TodayAttendanceVO today();

    /** 打卡记录分页（按角色限定范围：STAFF 仅自己，LEAD/ADMIN 可指定部门） */
    PageResult<AttendanceRecordVO> listRecords(String month, Long deptId, int page, int size);

    /** 月度统计（范围同上） */
    AttendanceStatisticsVO statistics(String month, Long deptId);
}
