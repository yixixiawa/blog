package com.example.demo.response.Enum;

import lombok.Getter;

@Getter
public enum UserStatusCode {

    SUCCESS(200, "登录成功"),
    REGISTER_SUCCESS(301, "注册成功"),
    PASSWORD_ERROR(302, "密码错误"),
    USER_NOT_FOUND(303, "用户不存在"),
    USER_BEEN_ACTIVE(304, "用户名已被使用"),
    EMPTY_USERNAME_PASSWORD(305, "用户名或密码为空"),

    ACCOUNT_DISABLED(306, "账号已被禁用"),
    ACCOUNT_EXPIRED(307, "账号已过期"),
    TOKEN_EXPIRED(308, "令牌已过期"),
    TOKEN_INVALID(309, "令牌无效"),
    ACCOUNT_LOCKED(310, "账号已被锁定"),
    SYSTEM_ERROR(500, "系统错误");

    private final int code;
    private final String message;

    UserStatusCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public static UserStatusCode getByCode(int code) {
        for (UserStatusCode statusCode : values()) {
            if (statusCode.getCode() == code) {
                return statusCode;
            }
        }
        return SYSTEM_ERROR;
    }
}