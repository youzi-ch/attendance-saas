package com.example.attendancesaas.organization.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 部门表（支持多级 parent_id；每租户内隔离）。
 */
@Data
@TableName("department")
public class Department implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long tenantId;
    private String name;
    private Long parentId;
    private Long leaderId;
    private Date createTime;
}
