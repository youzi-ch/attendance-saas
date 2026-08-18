package com.example.attendancesaas.auth.vo;

import lombok.Data;

import java.io.Serializable;

@Data
public class LoginVO implements Serializable {
    private String token;
    private String role;
    private Long tenantId;
    private String name;
}
