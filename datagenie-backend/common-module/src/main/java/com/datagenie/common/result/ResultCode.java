package com.datagenie.common.result;

import lombok.Getter;

/**
 * 统一响应状态码枚举
 */
@Getter
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    PARAM_ERROR(400, "参数校验失败"),
    BAD_REQUEST(400, "参数校验失败"),
    UNAUTHORIZED(401, "用户认证失败或者token过期"),
    FORBIDDEN(403, "用户没有相关权限"),
    NOT_FOUND(404, "请求资源不存在"),
    DATA_NOT_FOUND(404, "数据不存在"),
    CONFLICT(409, "资源冲突"),
    SYSTEM_ERROR(500, "服务器内部错误"),
    BIZ_ERROR(501, "业务处理异常");

    private final Integer code;
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
