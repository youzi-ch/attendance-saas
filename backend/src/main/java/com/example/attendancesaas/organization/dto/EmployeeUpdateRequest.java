package com.example.attendancesaas.organization.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 编辑员工请求。role/status 选填，提供时校验合法性。
 */
@Data
public class EmployeeUpdateRequest {

    @NotBlank(message = "姓名不能为空")
    private String name;

    @NotBlank(message = "手机号不能为空")
    private String phone;

    private Long deptId;
    private Long leaderId;

    private String role;      // STAFF / LEAD / ADMIN（选填）
    private String status;    // ACTIVE / DISABLED（用于禁用/启用，选填）
}
