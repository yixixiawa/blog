package com.example.demo.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "邮箱验证码发送请求体")
public class EmailVerificationRequest {
    @Schema(description = "邮箱", required = true)
    private String email;
}