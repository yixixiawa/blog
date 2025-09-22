package com.example.demo.Security.JWT;

import com.example.demo.Security.Utils.RedisUtils;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
public class JWTAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JWTAuthenticationFilter.class);

    @Autowired
    private jwtutils jwtUtils;

    @Autowired
    private RedisUtils redisUtils;

    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    // 白名单路径 - 与 SecurityConfig 保持完全一致
    private static final String[] WHITELIST_PATHS = {
            "/user/login",
            "/user/register",
            "/user/logout",
            "/upload/**",
            "/files/**",
            "/comment/list/**",
            "/comment/count/**",
            "/content",
            "/content/**", // 修改：使用 ** 匹配所有子路径
            "/tag",
            "/tag/**" // 修改：使用 ** 匹配所有子路径
    };

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String requestPath = request.getRequestURI();
        String method = request.getMethod();

        logger.debug("Processing request: {} {}", method, requestPath);

        // 检查是否是白名单路径
        if (isWhitelistedPath(requestPath)) {
            logger.debug("Request path {} is whitelisted, skipping JWT validation", requestPath);
            filterChain.doFilter(request, response);
            return;
        }

        try {
            String token = extractTokenFromRequest(request);

            if (token != null && jwtUtils.validateToken(token)) {
                String username = jwtUtils.getUsernameFromToken(token);

                // 检查Redis中是否有该token（如果使用了Redis存储）
                String redisToken = (String) redisUtils.get("token:" + username);

                if (redisToken != null && redisToken.equals(token)) {
                    // 创建认证对象，假设所有用户都有USER角色
                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                            username, null, Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER")));

                    // 设置到Spring Security上下文
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                    logger.info("用户 '{}' 已认证", username);
                } else {
                    logger.warn("Redis中未找到有效的token，可能已过期或注销");
                }
            } else {
                logger.debug("No valid token found for protected path: {}", requestPath);
            }
        } catch (ExpiredJwtException e) {
            logger.error("JWT token已过期: {}", e.getMessage());
        } catch (JwtException e) {
            logger.error("无效的JWT签名: {}", e.getMessage());
        } catch (Exception e) {
            logger.error("无法设置用户认证: {}", e.getMessage());
        }

        filterChain.doFilter(request, response);
    }

    private boolean isWhitelistedPath(String requestPath) {
        for (String pattern : WHITELIST_PATHS) {
            if (pathMatcher.match(pattern, requestPath)) {
                return true;
            }
        }
        return false;
    }

    private String extractTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}