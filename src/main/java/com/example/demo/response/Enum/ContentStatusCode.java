package com.example.demo.response.Enum;

import lombok.Getter;

@Getter
public enum ContentStatusCode {

    SUCCESS(200, "操作成功"),
    PARAM_ERROR(400, "参数不允许为空"),
    UNAUTHORIZED(401, "权限不足，无法进行添加操作"),
    NOT_FOUND(404, "该标签暂时还没添加相关文章"),
    INTERNAL_ERROR(500, "操作失败");

    private final int code;
    private final String message;

    ContentStatusCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public static ContentStatusCode getByCode(int code) {
        for (ContentStatusCode statusCode : values()) {
            if (statusCode.getCode() == code) {
                return statusCode;
            }
        }
        return INTERNAL_ERROR;
    }
}
