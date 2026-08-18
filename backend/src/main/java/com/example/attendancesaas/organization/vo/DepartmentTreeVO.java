package com.example.attendancesaas.organization.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 部门树节点（递归 children）。
 */
@Data
public class DepartmentTreeVO implements Serializable {

    private Long id;
    private String name;
    private Long parentId;
    private Long leaderId;
    private String leaderName;
    private List<DepartmentTreeVO> children;
}
