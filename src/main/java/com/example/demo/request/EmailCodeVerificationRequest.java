package com.example.demo.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "邮箱验证码校验请求体")
public class EmailCodeVerificationRequest {
    @Schema(description = "邮箱", required = true)
    private String email;

    @Schema(description = "验证码", required = true)
    private String code;
}