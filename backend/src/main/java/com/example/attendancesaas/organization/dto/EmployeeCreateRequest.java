package com.example.attendancesaas.organization.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 新建员工请求。密码选填，不填则默认使用手机号后 6 位（BCrypt 加密）。
 */
@Data
public class EmployeeCreateRequest {

    @NotBlank(message = "姓名不能为空")
    private String name;

    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    private Long deptId;
    private Long leaderId;

    @NotBlank(message = "角色不能为空")
    private String role;       // STAFF / LEAD / ADMIN

    private String password;  // 选填
}
