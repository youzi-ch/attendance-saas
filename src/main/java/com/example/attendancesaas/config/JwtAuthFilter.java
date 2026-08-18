package com.example.attendancesaas.config;

import com.example.attendancesaas.common.ErrorCode;
import com.example.attendancesaas.common.Result;
import com.example.attendancesaas.common.TenantContext;
import com.example.attendancesaas.common.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * JWT 认证过滤器：解析 Authorization: Bearer <token>，
 * 将 userId/tenantId/role 写入 TenantContext 与 SecurityContext。
 */
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private static final List<String> ANONYMOUS_PATHS = List.of("/auth/register", "/auth/login");

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String uri = request.getRequestURI();
        return ANONYMOUS_PATHS.stream().anyMatch(uri::equalsIgnoreCase)
                || "OPTIONS".equalsIgnoreCase(request.getMethod());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        try {
            String header = request.getHeader("Authorization");
            if (header == null || !header.startsWith("Bearer ")) {
                writeUnauthorized(response, "缺少 Authorization 头");
                return;
            }
            String token = header.substring(7);
            Claims claims;
            try {
                claims = JwtUtil.parse(token);
            } catch (JwtException | IllegalArgumentException e) {
                writeUnauthorized(response, "token 无效或已过期");
                return;
            }

            Long userId = JwtUtil.getUserId(claims);
            Long tenantId = JwtUtil.getTenantId(claims);
            String role = JwtUtil.getRole(claims);

            TenantContext.setTenantId(tenantId);

            var authorities = List.of(new SimpleGrantedAuthority("ROLE_" + role));
            var authentication = new UsernamePasswordAuthenticationToken(userId, null, authorities);
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authentication);

            chain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }

    private void writeUnauthorized(HttpServletResponse response, String detail) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        objectMapper.writeValue(response.getWriter(),
                Result.fail(ErrorCode.UNAUTHORIZED, detail));
    }
}
