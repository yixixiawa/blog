package com.example.demo.response.Enum;

import lombok.Getter;

/**
 * 通用状态码枚举
 */
@Getter
public enum GeneralStatusCode {

    // 成功状态码
    SUCCESS(200, "操作成功"),

    // 客户端错误 4xx
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未授权"),
    FORBIDDEN(403, "禁止访问"),
    NOT_FOUND(404, "资源不存在"),

    // 服务器错误 5xx
    INTERNAL_SERVER_ERROR(500, "系统内部错误"),
    SERVICE_UNAVAILABLE(503, "服务暂不可用");

    private final int code;
    private final String message;

    GeneralStatusCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public static GeneralStatusCode getByCode(int code) {
        for (GeneralStatusCode statusCode : values()) {
            if (statusCode.getCode() == code) {
                return statusCode;
            }
        }
        return INTERNAL_SERVER_ERROR;
    }
}