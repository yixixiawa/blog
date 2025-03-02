package com.example.demo.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration // 表示这是一个Spring配置类
@EnableWebSecurity // 启用Spring Security的Web安全支持
public class SecurityConfig {

    @Bean // 将此方法标记为Spring上下文的Bean提供者
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // 禁用跨站请求伪造（CSRF）保护
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/user/login", "/user/register").permitAll() // 允许未认证访问这些端点
                        .anyRequest().authenticated() // 其他请求需要认证
                )
                .formLogin(form -> form
                        .loginPage("/user/login") // 指定自定义登录页面的URL
                        .permitAll() // 允许所有人访问登录页面
                )
                .logout(logout -> logout
                        .logoutUrl("/user/logout") // 指定自定义注销URL
                        .permitAll() // 允许所有人访问注销URL
                );
        return http.build(); // 构建SecurityFilterChain对象
    }
}