package com.example.attendancesaas.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.attendancesaas.auth.entity.Tenant;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TenantMapper extends BaseMapper<Tenant> {
}
