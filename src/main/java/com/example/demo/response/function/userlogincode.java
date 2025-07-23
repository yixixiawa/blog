package com.example.demo.response.function;

import com.example.demo.response.Enum.UserStatusCode;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UserLoginCode {
    private int code;
    private String msg;

    // 使用枚举构造状态码响应
    public UserLoginCode(UserStatusCode statusCode) {
        this.code = statusCode.getCode();
        this.msg = statusCode.getMessage();
    }

    // 创建成功响应
    public static UserLoginCode success() {
        return new UserLoginCode(UserStatusCode.SUCCESS);
    }

    // 创建错误响应
    public static UserLoginCode error(UserStatusCode statusCode) {
        return new UserLoginCode(statusCode);
    }
}