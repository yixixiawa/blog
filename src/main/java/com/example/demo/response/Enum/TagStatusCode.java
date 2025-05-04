package com.example.demo.response.Enum;
// 
import lombok.Getter;

@Getter
public enum TagStatusCode {

    GET_TAG_NAME_SUCCESS(200, "获取标签名成功"),
    GET_TAG_NAME_FAIL(201, "获取标签名失败"),
    COULD_NOT_FIND_TAG(202, "找不到标签"),

    // 添加与多标签操作相关的状态码
    ADD_TAGS_SUCCESS(203, "添加标签成功"),
    ADD_TAGS_FAIL(204, "添加标签失败"),
    REMOVE_TAGS_SUCCESS(205, "移除标签成功"),
    REMOVE_TAGS_FAIL(206, "移除标签失败"),
    TAG_ALREADY_EXISTS(207, "标签已存在"),
    TAG_IN_USE(208, "标签正在使用中，无法删除"),
    UPDATE_TAGS_SUCCESS(209, "更新标签成功"),
    UPDATE_TAGS_FAIL(210, "更新标签失败"),
    INVALID_TAG_IDS(211, "无效的标签ID列表");

    private final int code;
    private final String message;

    TagStatusCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

}
