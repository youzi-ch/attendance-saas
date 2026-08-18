package com.example.attendancesaas.auth.service.impl;

import com.example.attendancesaas.auth.dto.LoginRequest;
import com.example.attendancesaas.auth.dto.RegisterRequest;
import com.example.attendancesaas.auth.entity.SysUser;
import com.example.attendancesaas.auth.entity.Tenant;
import com.example.attendancesaas.auth.mapper.SysUserMapper;
import com.example.attendancesaas.auth.mapper.TenantMapper;
import com.example.attendancesaas.auth.service.AuthService;
import com.example.attendancesaas.auth.vo.LoginVO;
import com.example.attendancesaas.auth.vo.UserInfoVO;
import com.example.attendancesaas.common.BizException;
import com.example.attendancesaas.common.ErrorCode;
import com.example.attendancesaas.common.JwtUtil;
import com.example.attendancesaas.common.LoginRateLimiter;
import com.example.attendancesaas.common.TenantContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class AuthServiceImpl implements AuthService {

    private final TenantMapper tenantMapper;
    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(TenantMapper tenantMapper, SysUserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.tenantMapper = tenantMapper;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public LoginVO register(RegisterRequest req) {
        if (!LoginRateLimiter.tryAcquire("reg:" + req.getAdminPhone())) {
            throw new BizException(ErrorCode.FORBIDDEN, "操作过于频繁，请稍后再试");
        }
        // 跨租户检查手机号是否已被使用（selectByPhone 已注解忽略租户过滤）
        SysUser exist = userMapper.selectByPhone(req.getAdminPhone());
        if (exist != null) {
            throw new BizException(ErrorCode.BAD_REQUEST, "该手机号已注册");
        }

        Tenant tenant = new Tenant();
        tenant.setCompanyName(req.getCompanyName());
        tenant.setCreateTime(new Date());
        tenantMapper.insert(tenant);

        // 注册后写入租户上下文，使管理员用户的 tenant_id 由拦截器自动注入
        TenantContext.setTenantId(tenant.getId());

        SysUser admin = new SysUser();
        admin.setName(req.getCompanyName() + "管理员");
        admin.setPhone(req.getAdminPhone());
        admin.setRole("ADMIN");
        admin.setPassword(passwordEncoder.encode(req.getPassword()));
        admin.setStatus("ACTIVE");
        admin.setCreateTime(new Date());
        userMapper.insert(admin);

        return buildLoginVO(admin);
    }

    @Override
    public LoginVO login(LoginRequest req) {
        if (!LoginRateLimiter.tryAcquire("login:" + req.getPhone())) {
            throw new BizException(ErrorCode.FORBIDDEN, "操作过于频繁，请稍后再试");
        }
        SysUser user = userMapper.selectByPhone(req.getPhone());
        if (user == null || !"ACTIVE".equals(user.getStatus())
                || !passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new BizException(ErrorCode.UNAUTHORIZED, "手机号或密码错误");
        }
        return buildLoginVO(user);
    }

    @Override
    public UserInfoVO currentUser() {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "用户不存在");
        }
        UserInfoVO vo = new UserInfoVO();
        vo.setId(user.getId());
        vo.setName(user.getName());
        vo.setPhone(user.getPhone());
        vo.setRole(user.getRole());
        vo.setTenantId(user.getTenantId());
        vo.setStatus(user.getStatus());
        return vo;
    }

    private LoginVO buildLoginVO(SysUser user) {
        LoginVO vo = new LoginVO();
        vo.setToken(JwtUtil.generate(user.getId(), user.getTenantId(), user.getRole()));
        vo.setRole(user.getRole());
        vo.setTenantId(user.getTenantId());
        vo.setName(user.getName());
        return vo;
    }
}
