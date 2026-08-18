package com.example.attendancesaas.attendance.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 今日打卡状态视图：供时钟卡渲染。
 * type 用于打卡接口返回，标识本次动作：IN（上班打卡）/ OUT（下班打卡）/ DONE（今日已完成）。
 */
@Data
public class TodayAttendanceVO implements Serializable {
    private String date;
    private String clockIn;
    private String clockOut;
    private String status;
    private boolean clockedIn;
    private boolean clockedOut;
    private String type;
}
