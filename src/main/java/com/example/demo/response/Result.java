package com.example.demo.response;

import com.example.demo.response.Enum.ContentStatusCode;
import com.example.demo.response.Enum.GeneralStatusCode;
import com.example.demo.response.Enum.TagStatusCode;
import com.example.demo.response.Enum.UserStatusCode;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "通用响应结果")
public class Result<T> {

    @Schema(description = "响应码，200表示成功，其他状态码见具体枚举", example = "200")
    private int code;

    @Schema(description = "响应消息", example = "操作成功")
    private String message;

    @Schema(description = "响应数据")
    private T data;

    /**
     * 成功,通用成功为200
     */
    private static final int SUCCESS_CODE = GeneralStatusCode.SUCCESS.getCode();
    public static final String SUCCESS_MESSAGE = GeneralStatusCode.SUCCESS.getMessage();

    /**
     * 失败,通用失败为500
     */
    public static final int ERROR_CODE = GeneralStatusCode.INTERNAL_SERVER_ERROR.getCode();
    public static final String ERROR_MESSAGE = GeneralStatusCode.INTERNAL_SERVER_ERROR.getMessage();

    public static <T> Result<T> success(T data) {
        return new Result<>(SUCCESS_CODE, SUCCESS_MESSAGE, data);
    }

    public static <T> Result<T> success(String message, T data) {
        return new Result<>(SUCCESS_CODE, message, data);
    }

    public static <T> Result<T> error() {
        return new Result<>(ERROR_CODE, ERROR_MESSAGE, null);
    }

    public static <T> Result<T> error(String message) {
        return new Result<>(ERROR_CODE, message, null);
    }

    public static <T> Result<T> error(int code, String message) {
        return new Result<>(code, message, null);
    }
    
    /**
     * 使用通用状态码创建响应
     */
    public static <T> Result<T> of(GeneralStatusCode statusCode, T data) {
        return new Result<>(statusCode.getCode(), statusCode.getMessage(), data);
    }
    
    /**
     * 使用通用状态码创建响应（无数据）
     */
    public static <T> Result<T> of(GeneralStatusCode statusCode) {
        return new Result<>(statusCode.getCode(), statusCode.getMessage(), null);
    }
    
    /**
     * 使用登录状态码创建响应
     */
    public static <T> Result<T> of(UserStatusCode statusCode, T data) {
        return new Result<>(statusCode.getCode(), statusCode.getMessage(), data);
    }
    
    /**
     * 使用登录状态码创建响应（无数据）
     */
    public static <T> Result<T> of(UserStatusCode statusCode) {
        return new Result<>(statusCode.getCode(), statusCode.getMessage(), null);
    }

//    有data
    public static <T> Result<T> of(ContentStatusCode CSC, T data) {
        return new Result<>(CSC.getCode(), CSC.getMessage(), data);
    }

//    无data
    public static <T> Result<T> of(ContentStatusCode CSC) {
        return new Result<>(CSC.getCode(), CSC.getMessage(), null);
    }

// 无data
    public static <T> Result<T> of(TagStatusCode CSC) {
        return new Result<>(CSC.getCode(), CSC.getMessage(), null);
    }

//    有data
    public static <T> Result<T> of(TagStatusCode CSC, T data) {
        return new Result<>(CSC.getCode(), CSC.getMessage(), data);
    }

    public boolean isSuccess() {
        // 现在所有成功状态码都统一为200，也可以兼容201(Created)
        return this.code == SUCCESS_CODE || this.code == 201;
    }
    
    public Result(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }
}