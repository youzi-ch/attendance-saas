package com.example.attendancesaas.organization.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 新建部门请求。
 */
@Data
public class DepartmentCreateRequest {

    @NotBlank(message = "部门名称不能为空")
    private String name;

    private Long parentId;   // 不填则为根部门
    private Long leaderId;   // 部门负责人（LEAD/ADMIN）
}
