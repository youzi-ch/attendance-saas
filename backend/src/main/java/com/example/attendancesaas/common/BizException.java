package com.example.attendancesaas.common;

import lombok.Getter;

/**
 * 业务异常：携带 ErrorCode，由 GlobalExceptionHandler 统一转换为 Result。
 */
@Getter
public class BizException extends RuntimeException {

    private final ErrorCode errorCode;

    public BizException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

    public BizException(ErrorCode errorCode, String detail) {
        super(detail);
        this.errorCode = errorCode;
    }
}
