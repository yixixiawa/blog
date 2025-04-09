package com.example.demo.Security.JWT;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;

public class jwtutils {

    @Autowired
    private RedisTemplate redisTemplate;

    public static String generateToken(String username,String password){

    }
}
