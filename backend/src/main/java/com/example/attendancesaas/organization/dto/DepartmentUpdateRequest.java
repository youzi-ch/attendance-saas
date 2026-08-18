package com.example.attendancesaas.organization.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 编辑部门请求。
 */
@Data
public class DepartmentUpdateRequest {

    @NotBlank(message = "部门名称不能为空")
    private String name;

    private Long parentId;
    private Long leaderId;
}
