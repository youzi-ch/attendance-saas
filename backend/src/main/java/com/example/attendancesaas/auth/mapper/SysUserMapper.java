package com.example.attendancesaas.auth.mapper;

import com.baomidou.mybatisplus.annotation.InterceptorIgnore;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.attendancesaas.auth.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {

    // 登录/注册按手机号查询为匿名上下文，需忽略租户行级过滤（tenantLine = "1" 关闭该拦截器）
    @InterceptorIgnore(tenantLine = "1")
    @Select("SELECT * FROM sys_user WHERE phone = #{phone}")
    SysUser selectByPhone(String phone);

    // 租户内手机号唯一性校验：显式带 tenant_id 并忽略自动拼接，避免上下文缺失时误判
    @InterceptorIgnore(tenantLine = "1")
    @Select("SELECT * FROM sys_user WHERE tenant_id = #{tenantId} AND phone = #{phone} LIMIT 1")
    SysUser selectByTenantAndPhone(@Param("tenantId") Long tenantId, @Param("phone") String phone);

    // 直属主管候选：本租户内主管/管理员且在职
    @InterceptorIgnore(tenantLine = "1")
    @Select("SELECT * FROM sys_user WHERE tenant_id = #{tenantId} AND role IN ('LEAD','ADMIN') AND status = 'ACTIVE'")
    List<SysUser> selectLeaders(@Param("tenantId") Long tenantId);
}
