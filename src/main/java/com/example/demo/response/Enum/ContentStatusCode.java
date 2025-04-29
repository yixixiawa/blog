package com.example.demo.response.Enum;

import lombok.Getter;

@Getter
public enum ContentStatusCode {

    SUCCESS(200, "操作成功"),
    ERROR_NOT_NULL(600, "参数不允许为空"),
    ERROR_NOT_PERMISSION(601,"权限不足，无法进行添加操作"),
    TAG_NO_CONTENT(602,"该标签暂时还没添加相关文章"),

    ERROR(500, "操作失败");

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
        return ERROR;
    }
}
