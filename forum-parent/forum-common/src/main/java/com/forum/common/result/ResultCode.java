package com.forum.common.result;

import lombok.Getter;

/**
 * 统一返回状态码枚举
 */
@Getter
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    FAILED(400, "操作失败"),
    UNAUTHORIZED(401, "未授权，请先登录"),
    FORBIDDEN(403, "拒绝访问"),
    NOT_FOUND(404, "请求地址不存在"),
    INTERNAL_SERVER_ERROR(500, "服务器内部错误"),
    TOKEN_EXPIRED(401, "Token已过期"),
    TOKEN_INVALID(401, "Token无效"),
    PARAM_VALIDATION_ERROR(400, "参数校验失败"),
    BUSINESS_ERROR(400, "业务异常"),
    DATA_NOT_FOUND(404, "数据不存在"),
    DATA_ALREADY_EXISTS(400, "数据已存在"),
    OPERATION_FAILED(500, "操作失败"),
    FREQUENCY_LIMIT(429, "请求过于频繁，请稍后再试");

    private final Integer code;
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
