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

                  // 用户认证相关
                  "/user/login",
                  "/user/register",
                  "/user/logout",

                  // 文件上传
                  "/upload/**",
                  "/files/**",

                  // 评论相关 - 公开接口
                  "/comment/list/**",
                  "/comment/count/**",

                  // 文章内容 - 公开读取接口（前台展示需要）
                  "/content",
                  "/content/**", // 简化：使用 ** 匹配所有子路径

                  // 标签相关 - 公开读取接口（前台展示需要）
                  "/tag",
                  "/tag/**" // 简化：使用 ** 匹配所有子路径
      };

      @Bean
      public CorsConfigurationSource corsConfigurationSource() {
            CorsConfiguration configuration = new CorsConfiguration();
            configuration.setAllowedOrigins(Arrays.asList("*")); // 允许所有来源
            configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
            configuration.setAllowedHeaders(
                        Arrays.asList("Authorization", "Content-Type", "X-Requested-With", "Accept", "Origin"));
            configuration.setExposedHeaders(Arrays.asList("Authorization")); // 允许前端访问这些响应头
            configuration.setAllowCredentials(false); // 保持为false，因为我们设置了允许所有来源
            configuration.setMaxAge(3600L);
            UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
            source.registerCorsConfiguration("/**", configuration);
            return source;
      }

      @Bean
      public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
            http.csrf(csrf -> csrf.disable())
                        .cors(cors -> cors.configurationSource(corsConfigurationSource())) // 启用 CORS
                        .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                        .authorizeHttpRequests(
                                    authorize -> authorize
                                                .requestMatchers(AUTH_WHITELIST).permitAll()
                                                .anyRequest().authenticated());

            // 添加JWT过滤器，在用户名密码过滤器之前
            http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
            return http.build();
      }
}
