package com.example.demo.DTO.function;

import com.example.demo.DTO.Enum.LoginStatusCode;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class userlogincode {
    private int code;
    private String msg;

    // 使用枚举构造状态码响应
    public userlogincode(LoginStatusCode statusCode) {
        this.code = statusCode.getCode();
        this.msg = statusCode.getMessage();
    }

    // 创建成功响应
    public static userlogincode success() {
        return new userlogincode(LoginStatusCode.SUCCESS);
    }

    // 创建错误响应
    public static userlogincode error(LoginStatusCode statusCode) {
        return new userlogincode(statusCode);
    }
}