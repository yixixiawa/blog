package com.example.demo.Controller;

import com.example.demo.response.Result;
import com.example.demo.Bean.User;
import com.example.demo.request.RegisterRequest;
import com.example.demo.request.EmailVerificationRequest;
import com.example.demo.request.EmailCodeVerificationRequest;
import com.example.demo.response.Enum.GeneralStatusCode;
import com.example.demo.response.Enum.UserStatusCode;
import com.example.demo.Security.JWT.jwtutils;
import com.example.demo.Security.Utils.RedisUtils;
import com.example.demo.Security.Utils.EmailValidation;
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

    @Autowired
    private EmailValidation emailValidation;

    @PostMapping("/send-verification-code")
    @Operation(summary = "发送邮箱验证码", description = "向指定邮箱发送注册验证码")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "发送成功", content = @Content(schema = @Schema(implementation = Result.class))),
            @ApiResponse(responseCode = "400", description = "邮箱格式错误或发送失败", content = @Content(schema = @Schema(implementation = Result.class)))
    })
    public Result<String> sendVerificationCode(@RequestBody EmailVerificationRequest request) {
        String email = request.getEmail();

        // 邮箱格式验证
        if (!EmailValidation.isValidEmailFormat(email)) {
            return Result.of(GeneralStatusCode.BAD_REQUEST, "邮箱格式不正确");
        }

        // 检查邮箱是否已被注册
        if (userService.findByEmail(email) != null) {
            return Result.of(UserStatusCode.CONFLICT, "邮箱已被注册");
        }

        // 发送验证码
        if (emailValidation.sendVerificationCode(email)) {
            return Result.success("验证码已发送，请查收邮件");
        } else {
            return Result.of(GeneralStatusCode.BAD_REQUEST, "发送失败，请稍后重试");
        }
    }

    @PostMapping("/verify-email-code")
    @Operation(summary = "验证邮箱验证码", description = "验证用户输入的邮箱验证码是否正确")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "验证成功", content = @Content(schema = @Schema(implementation = Result.class))),
            @ApiResponse(responseCode = "400", description = "验证码错误或已过期", content = @Content(schema = @Schema(implementation = Result.class)))
    })
    public Result<String> verifyEmailCode(@RequestBody EmailCodeVerificationRequest request) {
        String email = request.getEmail();
        String code = request.getCode();

        // 参数验证
        if (!EmailValidation.isValidEmailFormat(email) || code == null || code.trim().isEmpty()) {
            return Result.of(GeneralStatusCode.BAD_REQUEST, "邮箱或验证码不能为空");
        }

        // 验证验证码
        if (emailValidation.verifyCode(email, code)) {
            return Result.success("邮箱验证成功");
        } else {
            return Result.of(GeneralStatusCode.BAD_REQUEST, "验证码错误或已过期");
        }
    }

    @PostMapping("/register")
    @Operation(summary = "用户注册", description = "创建新用户账号（需要先验证邮箱验证码）")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "注册成功", content = @Content(schema = @Schema(implementation = Result.class))),
            @ApiResponse(responseCode = "400", description = "参数错误或用户名已存在", content = @Content(schema = @Schema(implementation = Result.class)))
    })
    public Result<String> register(@RequestBody RegisterRequest req) {
        // 参数验证
        if (req.getUsername() == null || req.getUsername().trim().isEmpty() ||
                req.getPassword() == null || req.getPassword().trim().isEmpty() ||
                req.getEmail() == null || req.getEmail().trim().isEmpty() ||
                req.getCode() == null || req.getCode().trim().isEmpty()) {
            return Result.of(GeneralStatusCode.BAD_REQUEST, "用户名、密码、邮箱和验证码不能为空");
        } // 邮箱格式验证
        if (!EmailValidation.isValidEmailFormat(req.getEmail())) {
            return Result.of(GeneralStatusCode.BAD_REQUEST, "邮箱格式不正确");
        }

        // 验证邮箱验证码
        if (!emailValidation.verifyCode(req.getEmail(), req.getCode())) {
            return Result.of(GeneralStatusCode.BAD_REQUEST, "验证码错误或已过期");
        }

        // 检查邮箱是否已被注册
        User existingEmailUser = userService.findByEmail(req.getEmail());
        System.out.println("检查邮箱: " + req.getEmail() + ", 查询结果: " + existingEmailUser);
        if (existingEmailUser != null) {
            System.out.println(
                    "找到已存在邮箱用户，用户ID: " + existingEmailUser.getUserId() + ", 邮箱: " + existingEmailUser.getEmail());
            return Result.of(UserStatusCode.CONFLICT, "邮箱已被注册");
        }

        // 检查用户名是否已存在
        User existingUsernameUser = userService.findByUsername(req.getUsername());
        System.out.println("检查用户名: " + req.getUsername() + ", 查询结果: " + existingUsernameUser);
        if (existingUsernameUser != null) {
            System.out.println("找到已存在用户名用户，用户ID: " + existingUsernameUser.getUserId() + ", 用户名: "
                    + existingUsernameUser.getUsername());
            return Result.of(UserStatusCode.CONFLICT, "用户名已存在");
        }

        // 构造User对象
        User user = new User();
        user.setUsername(req.getUsername());
        // 加密密码
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setEmail(req.getEmail());
        // 其他字段可按需设置

        // 保存用户
        userService.save(user);

        // 生成并存储JWT token
        jwtutils.generateToken(user.getUsername());

        return Result.of(UserStatusCode.REGISTER_SUCCESS, "注册成功");
    }

    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "验证用户凭据并返回JWT令牌")
    public Result<Map<String, Object>> login(@RequestBody User user) {
        // 参数验证
        if (user.getUsername() == null || user.getUsername().trim().isEmpty() ||
                user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            return Result.of(UserStatusCode.EMPTY_CREDENTIALS);
        }

        // 查询用户
        User userDB = userService.findByUsername(user.getUsername());

        // 用户不存在
        if (userDB == null) {
            return Result.of(UserStatusCode.NOT_FOUND);
        }

        // 验证密码
        if (!passwordEncoder.matches(user.getPassword(), userDB.getPassword())) {
            return Result.of(UserStatusCode.UNAUTHORIZED);
        }

        // 生成JWT令牌
        Map<String, Object> claims = new HashMap<>();
        claims.put("username", userDB.getUsername());
        claims.put("id", userDB.getUserId());
        String token = jwtutils.getToken(claims);

        // 存储token到Redis
        redisUtils.set("token:" + userDB.getUsername(), token);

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
            if (token != null && token.startsWith("Bearer ")) {
                String jwtToken = token.substring(7);
                String username = jwtutils.getUsernameFromToken(jwtToken);
                redisUtils.delete("token:" + username);
                System.out.println("用户" + username + "已退出，token清理成功");
                if (username != null) {
                    jwtutils.revokeToken(username);
                    return Result.success("退出成功");
                }
            }
            return Result.success("退出成功");
        } catch (Exception e) {
            return Result.success("退出成功");
        }
    }
}