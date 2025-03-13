package com.example.demo.Controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.demo.Bean.Result;
import com.example.demo.Bean.User;
import com.example.demo.Service.UserService;
import com.example.demo.Utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @PostMapping("/register")
    public Result register(@RequestBody User user) {
        // 参数验证
        if (user.getUsername() == null || user.getUsername().trim().isEmpty() ||
            user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            return Result.fail("用户名和密码不能为空");
        }
        
        // 检查用户名是否已存在
        if (userService.findByUsername(user.getUsername()) != null) {
            return Result.fail("用户名已存在");
        }
        
        // 加密密码并保存用户
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userService.save(user);
        return Result.success("注册成功");
    }

    @PostMapping("/login")
    public Result login(@RequestBody User user) {
        // 参数验证
        if (user.getUsername() == null || user.getUsername().trim().isEmpty() ||
            user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            return Result.fail("用户名和密码不能为空");
        }
        
        // 查询用户
        User userFromDb = userService.findByUsername(user.getUsername());
        
        // 验证密码
        if (userFromDb == null || !passwordEncoder.matches(user.getPassword(), userFromDb.getPassword())) {
            return Result.fail("登录失败，用户名或密码错误");
        }
        
        // 生成JWT令牌
        String token = JwtUtils.generateToken(user.getUsername());
        
        // 构建响应数据
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("token", token);
        
        // 不返回密码
        userFromDb.setPassword(null);
        responseData.put("user", userFromDb);
        
        return Result.success("登录成功", responseData);
    }

    @PostMapping("/logout")
    public Result logout() {
        // JWT是无状态的，客户端只需要删除token即可
        // 这里可以添加token黑名单逻辑，但需要额外的存储机制
        return Result.success("退出登录成功");
    }
}