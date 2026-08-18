package com.example.attendancesaas.attendance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 考勤记录（表 attendance_record）。tenant_id 由多租户拦截器自动注入。
 * status ∈ NORMAL / LATE / EARLY / ABSENT（打卡时按固定班次计算，见 AttendanceServiceImpl）。
 */
@Data
@TableName("attendance_record")
public class AttendanceRecord implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long tenantId;
    private Long userId;
    private LocalDate date;
    private LocalDateTime clockIn;
    private LocalDateTime clockOut;
    private String status;
    private LocalDateTime createTime;
}
