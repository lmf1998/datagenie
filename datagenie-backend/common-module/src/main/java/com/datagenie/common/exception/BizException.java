package com.datagenie.common.exception;

import com.datagenie.common.result.ResultCode;
import lombok.Getter;

/**
 * 业务异常
 */
@Getter
public class BizException extends RuntimeException {

    private final Integer code;
    private final String message;

    public BizException(ResultCode errorCodeEnum) {
        super(errorCodeEnum.getMessage());
        this.code = errorCodeEnum.getCode();
        this.message = errorCodeEnum.getMessage();
    }

    public BizException(Integer code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    public BizException(ResultCode errorCodeEnum, String customMessage) {
        super(customMessage);
        this.code = errorCodeEnum.getCode();
        this.message = customMessage;
    }
}
