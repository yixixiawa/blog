package com.example.demo.Security.Config;

import com.example.demo.Security.JWT.JWTAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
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
                        .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                        .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                        .authorizeHttpRequests(authorize -> authorize
                                    // 用户认证相关 - 允许所有方法
                                    .requestMatchers("/user/login", "/user/register", "/user/logout").permitAll()
                                    // 邮箱验证码相关 - 允许所有方法
                                    .requestMatchers("/user/send-verification-code", "/user/verify-email-code")
                                    .permitAll()

                                    // 评论查询相关 - 只允许GET
                                    .requestMatchers(HttpMethod.GET, "/comment/list/**", "/comment/count/**")
                                    .permitAll()

                                    // 内容查询相关 - 只允许GET
                                    .requestMatchers(HttpMethod.GET, "/content", "/content/**").permitAll()

                                    // 内容管理相关 - 需要认证（POST、PUT、DELETE）
                                    .requestMatchers(HttpMethod.POST, "/content", "/content/**").authenticated()
                                    .requestMatchers(HttpMethod.PUT, "/content/**").authenticated()
                                    .requestMatchers(HttpMethod.DELETE, "/content/**").authenticated()

                                    // 标签相关 - 精确控制（所有标签相关配置放在一起）
                                    .requestMatchers(HttpMethod.GET, "/tag", "/tag/**").permitAll()
                                    .requestMatchers(HttpMethod.POST, "/tag", "/tag/**").authenticated()
                                    .requestMatchers(HttpMethod.PUT, "/tag/**").authenticated()
                                    .requestMatchers(HttpMethod.DELETE, "/tag/**").authenticated()

                                    // 文件上传相关 - 需要认证
                                    .requestMatchers("/upload/**", "/files/**").authenticated()

                                    // 其他所有请求都需要认证
                                    .anyRequest().authenticated());

            http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
            return http.build();
      }
}
