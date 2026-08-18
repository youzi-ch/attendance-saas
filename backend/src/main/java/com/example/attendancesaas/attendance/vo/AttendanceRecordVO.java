package com.example.attendancesaas.attendance.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 打卡记录视图：日期/时间转为字符串便于前端展示，工时由后端计算。
 */
@Data
public class AttendanceRecordVO implements Serializable {
    private Long id;
    private String date;          // yyyy-MM-dd
    private String clockIn;       // yyyy-MM-dd HH:mm
    private String clockOut;      // yyyy-MM-dd HH:mm
    private String status;        // NORMAL / LATE / EARLY / ABSENT
    private Double workHours;     // 工时（小时，2 位小数）
    private String userName;
}
