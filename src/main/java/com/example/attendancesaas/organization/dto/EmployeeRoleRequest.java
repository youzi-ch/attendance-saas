package com.example.attendancesaas.organization.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 调整员工角色请求（仅 ADMIN）。
 */
@Data
public class EmployeeRoleRequest {

    @NotBlank(message = "角色不能为空")
    private String role;      // STAFF / LEAD / ADMIN
}
