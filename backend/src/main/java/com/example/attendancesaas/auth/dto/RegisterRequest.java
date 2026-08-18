package com.example.attendancesaas.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 企业开通请求：创建租户 + 默认管理员。
 */
@Data
public class RegisterRequest {

    @NotBlank(message = "公司名称不能为空")
    private String companyName;

    @NotBlank(message = "管理员手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String adminPhone;

    @NotBlank(message = "密码不能为空")
    private String password;

    // M1 暂未接短信网关，仅做非空校验占位；上线需替换为真实短信验证码校验（NFR-03）
    @NotBlank(message = "短信验证码不能为空")
    private String smsCode;
}
