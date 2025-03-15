package com.example.demo.Controller;

import com.example.demo.Bean.Result;
import com.example.demo.Bean.User;
import com.example.demo.Service.UserService;
import com.example.demo.Utils.JwtUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServlet;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/user")
@Tag(name = "用户管理", description = "用户注册、登录和退出相关接口")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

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

    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "验证用户凭据并返回JWT令牌")
    @SuppressWarnings("rawtypes")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "登录成功，返回token和用户信息", content = @Content(schema = @Schema(implementation = Result.class))),
            @ApiResponse(responseCode = "400", description = "参数错误或登录失败", content = @Content(schema = @Schema(implementation = Result.class)))
    })
    public Result login(@RequestBody User user, HttpServlet response) {
        // 参数验证
        if (user.getUsername() == null || user.getUsername().trim().isEmpty() ||
                user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            return Result.error("用户名和密码不能为空");
        }

        // 查询用户
        User userFromDb = userService.findByUsername(user.getUsername());

        // 验证密码
        if (userFromDb == null || !passwordEncoder.matches(user.getPassword(), userFromDb.getPassword())) {
            return Result.error("登录失败，用户名或密码错误");
        }

        // 生成JWT令牌
        String token = jwtUtils.generateToken(user.getUsername());

        // 构建响应数据
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("token", token);

        // 不返回密码
        userFromDb.setPassword(null);
        responseData.put("user", userFromDb);

        return Result.success("登录成功", responseData);
    }

    @PostMapping("/logout")
    @Operation(summary = "用户退出", description = "退出登录（客户端需要删除token）")
    @SuppressWarnings("rawtypes")
    @ApiResponse(responseCode = "200", description = "退出成功", content = @Content(schema = @Schema(implementation = Result.class)))
    public Result logout() {
        // JWT是无状态的，客户端只需要删除token即可
        // 这里可以添加token黑名单逻辑，但需要额外的存储机制
        return Result.success("退出登录成功");
    }
}