package com.example.demo.response.Enum;

import lombok.Getter;

/**
 * 通用状态码枚举
 */
@Getter
public enum GeneralStatusCode {
    
    SUCCESS(0, "操作成功"),
    ERROR(1, "操作失败"),
    SYSTEM_ERROR(500, "系统错误"),
    PARAM_ERROR(400, "参数错误"),
    UNAUTHORIZED(401, "未授权"),
    FORBIDDEN(403, "禁止访问"),
    NOT_FOUND(404, "资源不存在");
    
    private final int code;
    private final String message;
    
    GeneralStatusCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
    
    /**
     * 根据状态码获取对应的枚举
     */
    public static GeneralStatusCode getByCode(int code) {
        for (GeneralStatusCode statusCode : values()) {
            if (statusCode.getCode() == code) {
                return statusCode;
            }
        }
        return ERROR;
    }
}