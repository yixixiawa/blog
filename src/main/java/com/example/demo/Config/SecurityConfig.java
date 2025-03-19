package com.example.demo.Config;

import com.example.demo.Filter.JwtTokenFilter;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.ExceptionHandlingConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfigurationSource;

<<<<<<< HEAD
=======
/**
 * Spring Security 配置类
 * 用于配置认证和授权相关的安全策略
 */
>>>>>>> 545df5622ebab9ea598d250a91004f81e57fad2e
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

<<<<<<< HEAD
=======
    private final JwtTokenFilter jwtTokenFilter;
>>>>>>> 545df5622ebab9ea598d250a91004f81e57fad2e
    private final CorsConfigurationSource corsConfigurationSource;

    // 白名单路径
    private static final String[] AUTH_WHITELIST = {
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/user/login",
            "/user/register",
            "/getdata"
    };

<<<<<<< HEAD
    public SecurityConfig(CorsConfigurationSource corsConfigurationSource) {
=======
    public SecurityConfig(JwtTokenFilter jwtTokenFilter, CorsConfigurationSource corsConfigurationSource) {
        this.jwtTokenFilter = jwtTokenFilter;
>>>>>>> 545df5622ebab9ea598d250a91004f81e57fad2e
        this.corsConfigurationSource = corsConfigurationSource;
    }

    @Bean
<<<<<<< HEAD
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtTokenFilter jwtTokenFilter) throws Exception {
=======
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
>>>>>>> 545df5622ebab9ea598d250a91004f81e57fad2e
        http
                // 禁用 CSRF 保护，对于 API 服务通常不需要
                .csrf(AbstractHttpConfigurer::disable)
<<<<<<< HEAD
                .cors(cors -> cors.configurationSource(corsConfigurationSource))
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(exceptions -> configureExceptionHandling(exceptions))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(AUTH_WHITELIST).permitAll()
                        .anyRequest().authenticated())
                .addFilterBefore(jwtTokenFilter,
                        UsernamePasswordAuthenticationFilter.class)
=======

                // 配置 CORS
                .cors(cors -> cors.configurationSource(corsConfigurationSource))

                // 禁用基本认证和表单登录，我们使用 JWT
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)

                // 设置为无状态会话管理
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // 配置自定义异常处理
                .exceptionHandling(exceptions -> configureExceptionHandling(exceptions))

                // 配置访问权限
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(AUTH_WHITELIST).permitAll()
                        .anyRequest().authenticated())

                // 添加 JWT 过滤器
                .addFilterBefore(jwtTokenFilter, UsernamePasswordAuthenticationFilter.class)

                // 完全禁用所有安全头，让前端/浏览器决定
>>>>>>> 545df5622ebab9ea598d250a91004f81e57fad2e
                .headers(AbstractHttpConfigurer::disable);

        return http.build();
    }

<<<<<<< HEAD
=======
    // 配置异常处理
>>>>>>> 545df5622ebab9ea598d250a91004f81e57fad2e
    private void configureExceptionHandling(ExceptionHandlingConfigurer<HttpSecurity> exceptions) {
        exceptions
                .authenticationEntryPoint((request, response, authException) -> {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setContentType("application/json");
                    response.getWriter().write("{\"code\":401,\"message\":\"未授权\"}");
                })
                .accessDeniedHandler((request, response, accessDeniedException) -> {
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    response.setContentType("application/json");
                    response.getWriter().write("{\"code\":403,\"message\":\"拒绝访问\"}");
                });
    }
<<<<<<< HEAD
=======

>>>>>>> 545df5622ebab9ea598d250a91004f81e57fad2e
}