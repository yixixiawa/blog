package com.example.demo.Service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.Bean.User;


public interface UserService extends IService<User> {
    /**
     * 根据用户名查找用户
     * @param username 用户名
     * @return 用户对象，如果不存在则返回null
     */
    User findByUsername(String username);
}
