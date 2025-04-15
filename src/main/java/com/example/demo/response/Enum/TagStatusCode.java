package com.example.demo.response.Enum;


import lombok.Getter;

@Getter
public enum TagStatusCode {

    GET_TAG_NAME_SUCCESS(200, "获取标签名成功"),
    GET_TAG_NAME_FAIL(201, "获取标签名失败"),
    COULD_NOT_FIND_TAG(202, "找不到标签");


    private final int code;
    private final String message;

    TagStatusCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

}
