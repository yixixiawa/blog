package com.example.demo.Controller;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.example.demo.Bean.Result;
import com.example.demo.Bean.User;
import com.example.demo.Security.JWT.JwtUtils;
import com.example.demo.Service.UserService;
import com.example.demo.Utils.RedisUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@CrossOrigin
@RestController
@RequestMapping("/user")
@Tag(name = "用户管理", description = "用户注册、登录和退出相关接口")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private RedisUtils redisUtils;

    @PostMapping("/register")
    @Operation(summary = "用户注册", description = "创建新用户账号")
    @SuppressWarnings("rawtypes")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "注册成功", content = @Content(schema = @Schema(implementation = Result.class))),
            @ApiResponse(responseCode = "400", description = "参数错误或用户名已存在", content = @Content(schema = @Schema(implementation = Result.class)))
    })
    public Result register(@RequestBody User user) {
        // 参数验证
        if (user.getUsername() == null || user.getUsername().trim().isEmpty() ||
                user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            return Result.error("用户名和密码不能为空");
        }

        // 检查用户名是否已存在
        if (userService.findByUsername(user.getUsername()) != null) {
            return Result.error("用户名已存在");
        }
        // 加密密码并保存用户

        user.setPassword(passwordEncoder.encode(user.getPassword()));

        userService.save(user);
        return Result.success("注册成功");
    }
//
//    @PostMapping("/login")
//    @Operation(summary = "用户登录", description = "验证用户凭据并返回JWT令牌")
//    @SuppressWarnings("rawtypes")
//    @ApiResponses(value = {
//            @ApiResponse(responseCode = "200", description = "登录成功，返回token和用户信息", content = @Content(schema = @Schema(implementation = Result.class))),
//            @ApiResponse(responseCode = "400", description = "参数错误或登录失败", content = @Content(schema = @Schema(implementation = Result.class)))
//    })
//    public Result login(@RequestBody User user) {
//        // 参数验证
//        if (user.getUsername() == null || user.getUsername().trim().isEmpty() ||
//                user.getPassword() == null || user.getPassword().trim().isEmpty()) {
//            return Result.error("用户名和密码不能为空");
//        }
//
//        // 查询用户
//        User UserDB = userService.findByUsername(user.getUsername());
//
//        // 验证密码
//        if (UserDB == null || !passwordEncoder.matches(user.getPassword(), UserDB.getPassword())) {
//            return Result.error("用户名或密码错误");
//        }
//
//        // 生成JWT令牌
//        Map<String, Object> claims = new HashMap<>();
//        claims.put("username", UserDB.getUsername());
//        claims.put("id", UserDB.getUserId()); // Better to use ID instead of password
//        String token = jwtUtils.getToken(claims);
//
//        // Store token in Redis with expiration matching JWT expiration
//        // Convert milliseconds to seconds for Redis expiration
//        redisUtils.set("token:" + UserDB.getUsername(), token, 604800); // 7 days in seconds
//
//        // 构建响应数据
//        Map<String, Object> responseData = new HashMap<>();
//        responseData.put("token", token);
//
//        // 不返回密码
//        UserDB.setPassword(null);
//        responseData.put("user", UserDB);
//
//        return Result.success("登录成功", responseData);
//    }

        @PostMapping("/login")
    @Operation(summary = "用户登录", description = "验证用户凭据并返回JWT令牌")
    @SuppressWarnings("rawtypes")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "登录成功，返回token和用户信息", content = @Content(schema = @Schema(implementation = Result.class))),
            @ApiResponse(responseCode = "400", description = "参数错误或登录失败", content = @Content(schema = @Schema(implementation = Result.class)))
    })
    public Result login(@RequestBody User user) {
        // 参数验证
        if (user.getUsername() == null || user.getUsername().trim().isEmpty() ||
                user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            return Result.error("用户名和密码不能为空");
        }

        // 查询用户
        User UserDB = userService.findByUsername(user.getUsername());

        // 验证密码
        if (UserDB == null || !passwordEncoder.matches(user.getPassword(), UserDB.getPassword())) {
            return Result.error("用户名或密码错误");
        }

        // 构建响应数据
        Map<String, Object> responseData = new HashMap<>();

        // 不返回密码
        UserDB.setPassword(null);
        responseData.put("user", UserDB);

        return Result.success("登录成功", responseData);
    }

    @PostMapping("/logout")
    @Operation(summary = "用户退出", description = "退出登录并使token失效")
    @SuppressWarnings("rawtypes")
    @ApiResponse(responseCode = "200", description = "退出成功", content = @Content(schema = @Schema(implementation = Result.class)))
    public Result logout(@RequestHeader("Authorization") String token) {
        try {
            // Remove "Bearer " prefix if present
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
            }

            // Verify the token to get the username
            DecodedJWT jwt = jwtUtils.verify(token);
            String username = jwt.getClaim("username").asString();

            // Delete token from Redis
            if (username != null) {
                redisUtils.delete("token:" + username);
            }

            return Result.success("退出登录成功");
        } catch (Exception e) {
            return Result.error("退出登录失败: " + e.getMessage());
        }
    }
}