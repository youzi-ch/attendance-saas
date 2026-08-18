package com.example.attendancesaas.organization.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 员工视图对象（含部门名、主管名，便于前端直接渲染）。
 */
@Data
public class EmployeeVO implements Serializable {

    private Long id;
    private String name;
    private String phone;
    private Long deptId;
    private String deptName;
    private String role;          // STAFF / LEAD / ADMIN
    private Long leaderId;
    private String leaderName;
    private String status;        // ACTIVE / DISABLED
    private Date createTime;
}
