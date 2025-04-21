package com.example.demo.response.Bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@TableName("user")
@Schema(description = "用户实体类")
public class User {

    @TableId(value = "user_id", type = IdType.AUTO)
    @Schema(description = "用户ID", example = "1")
    private Integer userId;

    @Schema(description = "用户名", example = "admin", required = true)
    private String username;

    @Schema(description = "密码", example = "password123", required = true)
    private String password;
    
    @Schema(description = "邮箱", example = "user@example.com")
    private String email;
    
    @Schema(description = "头像URL", example = "https://example.com/avatar.jpg")
    private String avatar;
    
    @Schema(description = "创建时间", example = "2023-01-01 12:00:00")
    private String createTime;
    
    @Schema(description = "更新时间", example = "2023-01-01 12:00:00")
    private String updateTime;
    
    @Schema(description = "最后登录时间", example = "2023-01-01 12:00:00")
    private String lastLogin;
    
    @Schema(description = "是否激活", example = "true")
    private Boolean isActive;
    
    @Schema(description = "角色", example = "user")
    private String role;
}