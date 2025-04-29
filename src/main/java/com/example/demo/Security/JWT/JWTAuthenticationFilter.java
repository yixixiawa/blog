package com.example.demo.Security.JWT;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.example.demo.Security.Utils.RedisUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class JWTAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private jwtutils jwtUtils;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private RedisUtils redisUtils;

    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                   HttpServletResponse response, 
                                   FilterChain filterChain) 
                                   throws ServletException, IOException {
        
        // 获取Authorization请求头
        final String authHeader = request.getHeader("Authorization");
        
        // 如果没有Authorization头或格式不正确，放行给下一个过滤器处理
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }
        
        // 提取JWT Token
        final String jwt = authHeader.substring(7);
        
        try {
            // 验证Token
            DecodedJWT decodedJWT = jwtUtils.verify(jwt);
            String username = decodedJWT.getClaim("username").asString();
            
            // 检查Redis中是否有该Token
            String redisToken = (String) redisUtils.get("token:" + username);
            if (redisToken == null || !redisToken.equals(jwt)) {
                // Token不在Redis中或不匹配，认为已登出或无效
                filterChain.doFilter(request, response);
                return;
            }
            
            // 如果用户未认证
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                // 加载用户详情
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);
                
                // 创建认证Token
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                    userDetails,
                    null,
                    userDetails.getAuthorities()
                );
                
                // 设置认证详情
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                
                // 更新SecurityContextHolder
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        } catch (Exception e) {
            // Token验证失败，继续过滤链，由后续过滤器处理
            logger.error("JWT验证失败", e);
        }
        
        // 继续过滤链
        filterChain.doFilter(request, response);
    }
}
