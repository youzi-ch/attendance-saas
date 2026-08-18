package com.example.attendancesaas.auth.service;

import com.example.attendancesaas.auth.dto.LoginRequest;
import com.example.attendancesaas.auth.dto.RegisterRequest;
import com.example.attendancesaas.auth.vo.LoginVO;
import com.example.attendancesaas.auth.vo.UserInfoVO;

public interface AuthService {

    /** 企业开通：创建租户 + 默认管理员，返回登录态 */
    LoginVO register(RegisterRequest request);

    /** 登录：校验手机 + 密码，返回 JWT */
    LoginVO login(LoginRequest request);

    /** 当前登录用户信息（供 /auth/me 与顶栏渲染） */
    UserInfoVO currentUser();
}
