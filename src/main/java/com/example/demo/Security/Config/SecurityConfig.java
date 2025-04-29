package com.example.demo.Security.Config;

import com.example.demo.Security.JWT.JWTAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

        // 注入JWT过滤器
        @Autowired
        private JWTAuthenticationFilter jwtAuthenticationFilter;

        // 修复白名单路径，确保大小写与实际请求匹配
        private static final String[] AUTH_WHITELIST = {
                // Swagger UI & OpenAPI
                "/v3/api-docs/**",
                "/swagger-ui/**",
                "/swagger-ui.html",
                
                // 用户认证相关
                "/user/login",
                "/user/register",
                "/user/logout",
                
                // 前端数据接口
                "/getdata",
                "/getAllTag",
                "/getTagNameContent",
                
                // 注意这里修复了大小写问题 dataContent -> dataContent
                "/backside/dataContent", 
                "/backside/insertContent",
                "/backside/updateContent",
                "/backside/deleteContent/**",
                "/backside/gettag"
        };

        @Bean
        public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
                http
                        .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                        .csrf(csrf -> csrf.disable())
                        .sessionManagement(session -> session
                                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                        .authorizeHttpRequests(authorize -> authorize
                                .requestMatchers(AUTH_WHITELIST).permitAll()
                                .anyRequest().authenticated());

                // 添加JWT过滤器，在用户名密码过滤器之前
                http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

                return http.build();
        }

        @Bean
        public CorsConfigurationSource corsConfigurationSource() {
                CorsConfiguration configuration = new CorsConfiguration();
                configuration.setAllowedOrigins(Arrays.asList("*")); // 允许所有来源
                configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
                configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "X-Requested-With", "Accept"));
                configuration.setExposedHeaders(Arrays.asList("Authorization")); // 允许前端访问这些响应头
                configuration.setAllowCredentials(false); // 保持为false，解决跨域问题
                configuration.setMaxAge(3600L);
                
                UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
                source.registerCorsConfiguration("/**", configuration);
                return source;
        }
}
