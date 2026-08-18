package com.example.attendancesaas.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.TenantLineInnerInterceptor;
import com.example.attendancesaas.common.TenantContext;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.LongValue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis-Plus 多租户拦截器（核心亮点，计划书 §2.3）。
 * 对所有业务表查询/写入自动拼接 tenant_id = ?，业务代码零侵入。
 * tenant 表本身无 tenant_id 列，列入 ignoreTable。
 */
@Configuration
public class MybatisPlusConfig {

    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        // 分页拦截器置于租户拦截器之前，保证分页 SQL 与租户条件正确组合
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        interceptor.addInnerInterceptor(new TenantLineInnerInterceptor(new TenantLineHandlerImpl()));
        return interceptor;
    }

    static class TenantLineHandlerImpl implements com.baomidou.mybatisplus.extension.plugins.handler.TenantLineHandler {
        @Override
        public Expression getTenantId() {
            Long tid = TenantContext.getTenantId();
            if (tid == null) {
                // 匿名上下文（如登录按手机号查询已用 TenantHelper.ignoreTenant 包裹）兜底：
                // 返回一个不可能命中的值，避免误查他人数据。
                return new LongValue(-1L);
            }
            return new LongValue(tid);
        }

        @Override
        public String getTenantIdColumn() {
            return "tenant_id";
        }

        @Override
        public boolean ignoreTable(String tableName) {
            return "tenant".equalsIgnoreCase(tableName);
        }
    }
}
