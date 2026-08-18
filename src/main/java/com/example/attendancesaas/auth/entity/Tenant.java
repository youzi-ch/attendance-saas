package com.example.attendancesaas.auth.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 租户表（无 tenant_id 列，被多租户拦截器 ignoreTable 排除）。
 */
@Data
@TableName("tenant")
public class Tenant implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String companyName;
    private Date createTime;
}
