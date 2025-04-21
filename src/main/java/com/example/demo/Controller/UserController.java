package com.example.demo.Controller;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.example.demo.response.Result;
import com.example.demo.Bean.User;
import com.example.demo.response.Enum.GeneralStatusCode;
import com.example.demo.response.Enum.UserStatusCode;
import com.example.demo.Security.JWT.jwtutils;
import com.example.demo.Security.Utils.RedisUtils;
import com.example.demo.Service.UserService;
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
    private jwtutils jwtutils;

    @Autowired
    private RedisUtils redisUtils;

    @PostMapping("/register")
    @Operation(summary = "用户注册", description = "创建新用户账号")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "注册成功", content = @Content(schema = @Schema(implementation = Result.class))),
            @ApiResponse(responseCode = "400", description = "参数错误或用户名已存在", content = @Content(schema = @Schema(implementation = Result.class)))
    })
    public Result<String> register(@RequestBody User user) {
        // 参数验证
        if (user.getUsername() == null || user.getUsername().trim().isEmpty() ||
                user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            return Result.of(GeneralStatusCode.PARAM_ERROR);
        }

        // 检查用户名是否已存在
        if (userService.findByUsername(user.getUsername()) != null) {
            return Result.of(UserStatusCode.USER_BEEN_ACTIVE);
        }
        // 加密密码并保存用户
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userService.save(user);

        return Result.of(UserStatusCode.REGISTER_SUCCESS);
    }

    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "验证用户凭据并返回JWT令牌")
    public Result<Map<String, Object>> login(@RequestBody User user) {
        // 参数验证
        if (user.getUsername() == null || user.getUsername().trim().isEmpty() ||
                user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            return Result.of(UserStatusCode.EMPTY_USERNAME_PASSWORD);
        }

        // 查询用户
        User userDB = userService.findByUsername(user.getUsername());

        // 用户不存在
        if (userDB == null) {
            return Result.of(UserStatusCode.USER_NOT_FOUND);
        }

        // 验证密码
        if (!passwordEncoder.matches(user.getPassword(), userDB.getPassword())) {
            return Result.of(UserStatusCode.PASSWORD_ERROR);
        }

        // 生成JWT令牌
        Map<String, Object> claims = new HashMap<>();
        claims.put("username", userDB.getUsername());
        claims.put("id", userDB.getUserId());
        String token = jwtutils.getToken(claims);

        // 存储token到Redis
        redisUtils.set("token:" + userDB.getUsername(), token, 604800);

        // 构建响应数据
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("token", token);
        userDB.setPassword(null);
        responseData.put("user", userDB);

        return Result.of(UserStatusCode.SUCCESS, responseData);
    }

    @PostMapping("/logout")
    @Operation(summary = "用户退出", description = "退出登录并使token失效")
    @ApiResponse(responseCode = "200", description = "退出成功", content = @Content(schema = @Schema(implementation = Result.class)))
    public Result<String> logout(@RequestHeader(value = "Authorization", required = false) String token) {
        try {
            // 如果没有提供token，直接返回成功
            if (token == null || token.isEmpty()) {
                return Result.success("退出登录成功");
            }

            // Remove "Bearer " prefix if present
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }

            // 尝试验证token并获取用户名
            try {
                DecodedJWT jwt = jwtutils.verify(token);
                String username = jwt.getClaim("username").asString();

                // Delete token from Redis
                if (username != null) {
                    redisUtils.delete("token:" + username);
                }
            } catch (Exception e) {
                // 如果token验证失败，忽略异常，仍然返回退出成功
                System.out.println("Token verification failed during logout: " + e.getMessage());
            }

            return Result.success("退出登录成功");
        } catch (Exception e) {
            return Result.success("退出登录成功"); // 即使发生错误，也返回成功
        }
    }
}