package com.example.attendancesaas.attendance.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 月度考勤统计视图（FR-ATT-04）。
 * 范围：STAFF 仅自己；LEAD 本部门；ADMIN 全租户（均受 tenant_id 隔离）。
 */
@Data
public class AttendanceStatisticsVO implements Serializable {
    private long totalDays;       // 有打卡记录的天数
    private long normalCount;
    private long lateCount;
    private long earlyCount;
    private long absentCount;
    private double avgWorkHours;   // 平均工时（小时，2 位小数）
    private double attendanceRate; // 出勤率（百分比，2 位小数）
}
