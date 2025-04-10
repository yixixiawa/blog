package com.example.demo.response.Enum;

import lombok.Getter;

@Getter
public enum ContentStatusCode {

    SUCCESS(200, "操作成功"),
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
