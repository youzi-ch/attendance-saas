package com.example.attendancesaas.organization.controller;

import com.example.attendancesaas.common.PageResult;
import com.example.attendancesaas.common.Result;
import com.example.attendancesaas.organization.dto.DepartmentCreateRequest;
import com.example.attendancesaas.organization.dto.DepartmentUpdateRequest;
import com.example.attendancesaas.organization.dto.EmployeeCreateRequest;
import com.example.attendancesaas.organization.dto.EmployeeRoleRequest;
import com.example.attendancesaas.organization.dto.EmployeeUpdateRequest;
import com.example.attendancesaas.organization.service.OrganizationService;
import com.example.attendancesaas.organization.vo.DepartmentTreeVO;
import com.example.attendancesaas.organization.vo.EmployeeVO;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 组织管理接口（FR-ORG-02~05）。读接口任意登录用户可见，写接口仅 ADMIN。
 * 路径统一前缀 /api/organization（context-path 已含 /api）。
 */
@RestController
@RequestMapping("/api/organization")
public class OrganizationController {

    private final OrganizationService organizationService;

    public OrganizationController(OrganizationService organizationService) {
        this.organizationService = organizationService;
    }

    // ---------------- 部门 ----------------

    @GetMapping("/departments/tree")
    public Result<List<DepartmentTreeVO>> departmentTree() {
        return Result.success(organizationService.departmentTree());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/departments")
    public Result<Long> createDepartment(@Valid @RequestBody DepartmentCreateRequest request) {
        return Result.success(organizationService.createDepartment(request));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/departments/{id}")
    public Result<Void> updateDepartment(@PathVariable Long id, @Valid @RequestBody DepartmentUpdateRequest request) {
        organizationService.updateDepartment(id, request);
        return Result.success();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/departments/{id}")
    public Result<Void> deleteDepartment(@PathVariable Long id) {
        organizationService.deleteDepartment(id);
        return Result.success();
    }

    // ---------------- 员工 ----------------

    @GetMapping("/employees")
    public Result<PageResult<EmployeeVO>> listEmployees(
            @RequestParam(required = false) Long deptId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(organizationService.listEmployees(deptId, keyword, page, size));
    }

    @GetMapping("/employees/leaders")
    public Result<List<EmployeeVO>> leaders() {
        return Result.success(organizationService.leaders());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/employees")
    public Result<Long> createEmployee(@Valid @RequestBody EmployeeCreateRequest request) {
        return Result.success(organizationService.createEmployee(request));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/employees/{id}")
    public Result<Void> updateEmployee(@PathVariable Long id, @Valid @RequestBody EmployeeUpdateRequest request) {
        organizationService.updateEmployee(id, request);
        return Result.success();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/employees/{id}/role")
    public Result<Void> changeRole(@PathVariable Long id, @Valid @RequestBody EmployeeRoleRequest request) {
        organizationService.changeRole(id, request);
        return Result.success();
    }
}
