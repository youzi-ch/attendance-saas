package com.example.attendancesaas.common;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 分页结果包装：{ total, page, size, list }（计划书 §5.2 员工列表分页返回）。
 */
@Data
public class PageResult<T> implements Serializable {

    private long total;
    private long page;
    private long size;
    private List<T> list;

    public static <T> PageResult<T> of(long total, long page, long size, List<T> list) {
        PageResult<T> r = new PageResult<>();
        r.total = total;
        r.page = page;
        r.size = size;
        r.list = list;
        return r;
    }
}
