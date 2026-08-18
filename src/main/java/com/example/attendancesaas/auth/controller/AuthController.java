package com.example.attendancesaas.auth.controller;

import com.example.attendancesaas.auth.dto.LoginRequest;
import com.example.attendancesaas.auth.dto.RegisterRequest;
import com.example.attendancesaas.auth.service.AuthService;
import com.example.attendancesaas.auth.vo.LoginVO;
import com.example.attendancesaas.auth.vo.UserInfoVO;
import com.example.attendancesaas.common.Result;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /** 企业自助开通（匿名） */
    @PostMapping("/register")
    public Result<LoginVO> register(@Valid @RequestBody RegisterRequest request) {
        return Result.success(authService.register(request));
    }

    /** 登录签发 JWT（匿名） */
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginRequest request) {
        return Result.success(authService.login(request));
    }

    /** 当前登录用户（前端进入需登录页时拉取，渲染顶栏用户名） */
    @GetMapping("/me")
    public Result<UserInfoVO> me() {
        return Result.success(authService.currentUser());
    }

    /** 退出：无服务端会话，由前端清除 token 即可 */
    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success();
    }
}
