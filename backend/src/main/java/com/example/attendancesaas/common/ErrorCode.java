package com.example.attendancesaas.common;

import lombok.Getter;

/**
 * 错误码表（计划书 §4.2）：
 * 0 成功 / 40100 未登录 / 40300 越权 / 40400 不存在 / 40000 参数错 / 50000 内部错
 */
@Getter
public enum ErrorCode {

    SUCCESS(0, "success"),
    UNAUTHORIZED(40100, "未登录或登录已失效"),
    FORBIDDEN(40300, "无权限或跨租户越权"),
    NOT_FOUND(40400, "资源不存在"),
    BAD_REQUEST(40000, "参数校验失败"),
    INTERNAL_ERROR(50000, "服务内部错误");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
