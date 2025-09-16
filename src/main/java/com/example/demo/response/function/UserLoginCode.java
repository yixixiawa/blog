package com.example.demo.response.function;package com.example.demo.response.function;



import com.example.demo.response.Enum.UserStatusCode;import com.example.demo.response.Enum.UserStatusCode;

import lombok.Data;import lombok.Data;

import lombok.NoArgsConstructor;import lombok.NoArgsConstructor;



@Data@Data

@NoArgsConstructor@NoArgsConstructor

public class UserLoginCode {public class UserLoginCode {

    private int code;    private int code;

    private String msg;    private String msg;



    // 使用枚举构造状态码响应    // 使用枚举构造状态码响应

    public UserLoginCode(UserStatusCode statusCode) {    public UserLoginCode(UserStatusCode statusCode) {

        this.code = statusCode.getCode();        this.code = statusCode.getCode();

        this.msg = statusCode.getMessage();        this.msg = statusCode.getMessage();

    }    }



    // 创建成功响应    // 创建成功响应

    public static UserLoginCode success() {    public static UserLoginCode success() {

        return new UserLoginCode(UserStatusCode.SUCCESS);        return new UserLoginCode(UserStatusCode.SUCCESS);

    }    }



    // 创建错误响应    // 创建错误响应

    public static UserLoginCode error(UserStatusCode statusCode) {    public static UserLoginCode error(UserStatusCode statusCode) {

        return new UserLoginCode(statusCode);        return new UserLoginCode(statusCode);

    }    }

}}