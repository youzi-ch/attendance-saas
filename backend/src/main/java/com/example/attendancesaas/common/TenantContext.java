package com.example.attendancesaas.common;

/**
 * 租户上下文：基于 ThreadLocal 保存当前请求的 tenantId，
 * 由 JwtAuthFilter 在每次请求入口写入，供多租户拦截器拼接 tenant_id 条件。
 * 业务代码零侵入（计划书 §2.3 / 代码计划 §2.2）。
 */
public class TenantContext {

    private static final ThreadLocal<Long> TENANT_ID = new ThreadLocal<>();

    public static void setTenantId(Long tenantId) {
        TENANT_ID.set(tenantId);
    }

    public static Long getTenantId() {
        return TENANT_ID.get();
    }

    public static void clear() {
        TENANT_ID.remove();
    }
}
