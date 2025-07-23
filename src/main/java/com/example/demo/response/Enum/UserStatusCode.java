package com.example.demo.response.Enum;

import lombok.Getter;

@Getter
public enum UserStatusCode {

    // 成功状态码
    SUCCESS(200, "登录成功"),
    REGISTER_SUCCESS(201, "注册成功"), // 201 Created 更适合注册成功

    // 客户端错误 4xx
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "用户名或密码错误"),
    FORBIDDEN(403, "账号已被禁用"),
    NOT_FOUND(404, "用户不存在"),
    CONFLICT(409, "用户名已被使用"),

    // 认证相关错误
    EMPTY_CREDENTIALS(422, "用户名或密码为空"),
    ACCOUNT_EXPIRED(423, "账号已过期"),
    ACCOUNT_LOCKED(423, "账号已被锁定"),
    TOKEN_EXPIRED(401, "令牌已过期"),
    TOKEN_INVALID(401, "令牌无效"),

    // 服务器错误 5xx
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