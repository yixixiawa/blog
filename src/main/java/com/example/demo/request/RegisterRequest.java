package com.example.demo.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "用户注册请求体")
public class RegisterRequest {
    @Schema(description = "用户名", required = true)
    private String username;

    @Schema(description = "密码", required = true)
    private String password;

    @Schema(description = "邮箱", required = true)
    private String email;

    @Schema(description = "验证码", required = true)
    private String code;
}
