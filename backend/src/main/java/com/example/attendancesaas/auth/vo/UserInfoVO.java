package com.example.attendancesaas.auth.vo;

import lombok.Data;

import java.io.Serializable;

@Data
public class UserInfoVO implements Serializable {
    private Long id;
    private String name;
    private String phone;
    private String role;
    private Long tenantId;
    private String status;
}
