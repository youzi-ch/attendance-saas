package com.example.attendancesaas.auth.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 员工/用户表（每租户内手机号唯一；role ∈ STAFF/LEAD/ADMIN；status ∈ ACTIVE/DISABLED）。
 */
@Data
@TableName("sys_user")
public class SysUser implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long tenantId;
    private Long deptId;
    private String name;
    private String phone;
    private String role;        // STAFF / LEAD / ADMIN
    private String password;    // BCrypt
    private Long leaderId;
    private String status;      // ACTIVE / DISABLED
    private Date createTime;
}
