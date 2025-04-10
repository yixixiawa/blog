package com.example.demo.response.Enum;

import lombok.Getter;

@Getter
public enum UserStatusCode {

    SUCCESS(200, "登录成功"),
    PASSWORD_ERROR(201, "密码错误"),
    USER_NOT_FOUND(202, "用户不存在"),
    EMPTY_USERNAME_PASSWORD(203, "用户名或密码为空"),
    ACCOUNT_LOCKED(204, "账号已被锁定"),
    ACCOUNT_DISABLED(205, "账号已被禁用"),
    ACCOUNT_EXPIRED(206, "账号已过期"),
    TOKEN_EXPIRED(207, "令牌已过期"),
    TOKEN_INVALID(208, "令牌无效"),
    SYSTEM_ERROR(500, "系统错误");

    private final int code;
    private final String message;

    UserStatusCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    /**
     * 根据状态码获取对应的枚举
     */
    public static UserStatusCode getByCode(int code) {
        for (UserStatusCode statusCode : values()) {
            if (statusCode.getCode() == code) {
                return statusCode;
            }
        }
        return SYSTEM_ERROR;
    }
}