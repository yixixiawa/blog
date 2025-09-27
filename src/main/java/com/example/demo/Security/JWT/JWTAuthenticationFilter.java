package com.example.demo.Security.JWT;

import com.example.demo.Security.Utils.RedisUtils;
import com.example.demo.Security.Utils.SecurityUtils;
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

    // 白名单路径 - 需要根据HTTP方法进行精确匹配
    private static final String[] WHITELIST_PATHS = {
            "/user/login",
            "/user/register",
            "/user/logout",
            "/user/send-verification-code",
            "/user/verify-email-code",
            "/upload/**",
            "/files/**",
            "/comment/list/**",
            "/comment/count/**",
            "/content",
            "/content/**"
    };

    // GET方法的白名单路径
    private static final String[] GET_WHITELIST_PATHS = {
            "/tag",
            "/tag/**"
    };

    @SuppressWarnings("null")
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String requestPath = request.getRequestURI();
        String method = request.getMethod();
        String clientIp = SecurityUtils.getClientIpAddress(request);

        logger.debug("Processing request: {} {} from IP: {}", method, requestPath, clientIp);

        // 检查是否是白名单路径
        if (isWhitelistedPath(requestPath, method)) {
            logger.debug("Request path {} {} is whitelisted, skipping JWT validation", method, requestPath);
            filterChain.doFilter(request, response);
            return;
        }

        // 检查是否是需要认证的操作
        boolean isModifyOperation = SecurityUtils.isModifyOperation(method);
        boolean hasRequestBody = SecurityUtils.hasRequestBody(request);
        String token = extractTokenFromRequest(request);
        boolean isAuthenticated = false;

        try {
            if (token != null && jwtUtils.validateToken(token)) {
                String username = jwtUtils.getUsernameFromToken(token);

                // 检查Redis中是否有该token
                String redisToken = (String) redisUtils.get("token:" + username);

                if (redisToken != null && redisToken.equals(token)) {
                    // 创建认证对象，假设所有用户都有USER角色
                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                            username, null, Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER")));

                    // 设置到Spring Security上下文
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                    SecurityUtils.logSuccessfulAuthentication(request, username);
                    isAuthenticated = true;
                } else {
                    logger.warn("Redis中未找到有效的token，用户可能已登出 - IP: {}, Path: {} {}", clientIp, method, requestPath);
                    SecurityUtils.logAuthenticationFailure(request, "Token not found in Redis", token);
                }
            }

            // 记录非法操作尝试
            if (!isAuthenticated && (isModifyOperation || hasRequestBody)) {
                SecurityUtils.logSuspiciousActivity(request, method, requestPath, clientIp, token, hasRequestBody);
            }

        } catch (ExpiredJwtException e) {
            logger.error("JWT token已过期 - IP: {}, Path: {} {}, Error: {}",
                    clientIp, method, requestPath, e.getMessage());
            SecurityUtils.logAuthenticationFailure(request, "Token expired", token);
            if (isModifyOperation || hasRequestBody) {
                SecurityUtils.logSuspiciousActivity(request, method, requestPath, clientIp, token, hasRequestBody);
            }
        } catch (JwtException e) {
            logger.error("无效的JWT签名 - IP: {}, Path: {} {}, Error: {}",
                    clientIp, method, requestPath, e.getMessage());
            SecurityUtils.logAuthenticationFailure(request, "Invalid JWT signature", token);
            if (isModifyOperation || hasRequestBody) {
                SecurityUtils.logSuspiciousActivity(request, method, requestPath, clientIp, token, hasRequestBody);
            }
        } catch (Exception e) {
            logger.error("无法设置用户认证 - IP: {}, Path: {} {}, Error: {}",
                    clientIp, method, requestPath, e.getMessage());
            SecurityUtils.logAuthenticationFailure(request, "Authentication setup failed", token);
            if (isModifyOperation || hasRequestBody) {
                SecurityUtils.logSuspiciousActivity(request, method, requestPath, clientIp, token, hasRequestBody);
            }
        }

        filterChain.doFilter(request, response);
    }

    private boolean isWhitelistedPath(String requestPath, String method) {
        // 检查通用白名单路径（所有HTTP方法）
        for (String pattern : WHITELIST_PATHS) {
            if (pathMatcher.match(pattern, requestPath)) {
                return true;
            }
        }

        // 检查GET方法特定的白名单路径
        if ("GET".equalsIgnoreCase(method)) {
            for (String pattern : GET_WHITELIST_PATHS) {
                if (pathMatcher.match(pattern, requestPath)) {
                    return true;
                }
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