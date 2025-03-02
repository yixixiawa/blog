package com.example.demo.Controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.demo.Bean.Result;
import com.example.demo.Bean.User;
import com.example.demo.Service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.example.demo.Utils.sha256;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")

    public Result register(@RequestBody User user) {
        // 获取user参数
        // user密码sha256加密
        user.setPassword(sha256.encrypt(user.getPassword()));
        userService.save(user);
        // 这里继续处理注册逻辑...

        return Result.success("注册成功");
    }

//    登录出现401错误，无法验证用户登录信息
    @GetMapping("/login")
    public Result login(@RequestBody User user) {
        if (user == null || user.getPassword() == null) {
            return Result.fail("Login failed, please ensure all information is complete");
        }
        // Encrypt the input password
        String encryptedPassword = sha256.encrypt(user.getPassword());
        // Create a query wrapper with the encrypted password
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", user.getUsername());
        queryWrapper.eq("password", encryptedPassword);
        // Fetch the user from the database
        User userFromDb = userService.getOne(queryWrapper);
        if (userFromDb == null) {
            return Result.fail("Login failed, username or password is incorrect");
        }
        return Result.success("Login successful", userFromDb);
    }
}


