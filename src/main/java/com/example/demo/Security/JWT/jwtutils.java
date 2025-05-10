package com.example.demo.Security.JWT;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTCreator;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Component
public class jwtutils {

    @Value("${jwt.secret:defaultSecret}")
    private String secret;

    @Value("${jwt.expiration:604800}")
    private long expiration; // 默认7天，单位为秒

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 生成JWT令牌
     *
     * @param claims 自定义声明信息
     * @return JWT令牌字符串
     */
    public String getToken(Map<String, Object> claims) {
        Date expirationDate = new Date(System.currentTimeMillis() + expiration * 1000);

        JWTCreator.Builder builder = JWT.create()
                .withIssuer("auth-service")
                .withIssuedAt(new Date())
                .withExpiresAt(expirationDate);

        // 添加自定义声明
        claims.forEach((key, value) -> {
            if (value != null) {  // Add null check
                if (value instanceof String) {
                    builder.withClaim(key, (String) value);
                } else if (value instanceof Integer) {
                    builder.withClaim(key, (Integer) value);
                } else if (value instanceof Long) {
                    builder.withClaim(key, (Long) value);
                } else if (value instanceof Boolean) {
                    builder.withClaim(key, (Boolean) value);
                } else if (value instanceof Double) {
                    builder.withClaim(key, (Double) value);
                }
            }
        });
        String token = builder.sign(Algorithm.HMAC256(secret));

        // 如果包含用户名，将令牌存储在Redis中
        if (claims.containsKey("username") && claims.get("username") != null) {
            String username = claims.get("username").toString();
            try {
                redisTemplate.opsForValue().set("token:" + username, token, expiration, TimeUnit.SECONDS);
            } catch (Exception e) {
                // 如果Redis操作失败，记录日志但不阻止令牌生成
                System.err.println("无法在Redis中存储令牌: " + e.getMessage());
            }
        }

        return token;
    }

    /**
     * 验证JWT令牌
     *
     * @param token JWT令牌
     * @return 解码后的JWT
     * @throws JWTVerificationException 如果令牌无效
     */
    public DecodedJWT verify(String token) throws JWTVerificationException {
        try {
            JWTVerifier verifier = JWT.require(Algorithm.HMAC256(secret))
                    .withIssuer("auth-service")
                    .build();

            DecodedJWT jwt = verifier.verify(token);

            // 验证令牌是否在Redis中（是否被撤销）
            String username = jwt.getClaim("username").asString();
            if (username != null) {
                try {
                    Object storedToken = redisTemplate.opsForValue().get("token:" + username);
                    // 如果Redis中没有令牌或令牌不匹配，但仍在有效期内，允许通过（降级处理）
                    if (storedToken == null) {
                        // 检查令牌是否在有效期内
                        Date expirationDate = jwt.getExpiresAt();
                        if (expirationDate != null && expirationDate.after(new Date())) {
                            // 令牌在有效期内，尝试重新存储到Redis
                            redisTemplate.opsForValue().set("token:" + username, token, 
                                    (expirationDate.getTime() - System.currentTimeMillis()) / 1000, 
                                    TimeUnit.SECONDS);
                            return jwt;  // 允许通过验证
                        }
                    }
                    // 如果Redis中有令牌，继续常规验证逻辑
                    else if (token.equals(storedToken.toString())) {
                        return jwt;  // 令牌有效
                    }
                    throw new JWTVerificationException("令牌已被撤销或不存在");
                } catch (Exception e) {
                    if (!(e instanceof JWTVerificationException)) {
                        // Redis连接问题，如果令牌解析成功且未过期，则允许通过
                        Date expirationDate = jwt.getExpiresAt();
                        if (expirationDate != null && expirationDate.after(new Date())) {
                            return jwt;  // 允许通过验证
                        }
                    }
                    throw e;  // 重新抛出异常
                }
            }
            return jwt;
        } catch (JWTVerificationException e) {
            throw e;
        }
    }

    /**
     * 从JWT令牌中获取用户名
     *
     * @param token JWT令牌
     * @return 用户名
     */
    public String getUsernameFromToken(String token) {
        DecodedJWT jwt = verify(token);
        return jwt.getClaim("username").asString();
    }

    /**
     * 从JWT令牌中获取用户ID
     *
     * @param token JWT令牌
     * @return 用户ID
     */
    public Long getUserIdFromToken(String token) {
        DecodedJWT jwt = verify(token);
        return jwt.getClaim("id").asLong();
    }

    /**
     * 撤销用户的JWT令牌
     *
     * @param username 用户名
     */
    public void revokeToken(String username) {
        if (username != null) {
            redisTemplate.delete("token:" + username);
        }
    }

    /**
     * 检查令牌是否有效
     *
     * @param token JWT令牌
     * @return 是否有效
     */
    public boolean isTokenValid(String token) {
        try {
            verify(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 获取令牌过期时间
     *
     * @param token JWT令牌
     * @return 过期时间Date对象
     */
    public Date getExpirationDateFromToken(String token) {
        DecodedJWT jwt = JWT.decode(token);
        return jwt.getExpiresAt();
    }

    /**
     * 验证令牌是否有效
     * 此方法供JWTAuthenticationFilter使用
     *
     * @param token JWT令牌
     * @return 是否有效
     */
    public boolean validateToken(String token) {
        try {
            DecodedJWT jwt = verify(token);
            
            if (jwt == null) {
                return false;
            }
            
            // 检查是否过期
            Date expirationDate = jwt.getExpiresAt();
            if (expirationDate != null && expirationDate.before(new Date())) {
                return false;
            }
            
            // 获取用户名，检查Redis中是否存在该token
            String username = jwt.getClaim("username").asString();
            if (username == null) {
                return false;
            }
            
            // 检查token是否在Redis中
            Object redisToken = redisTemplate.opsForValue().get("token:" + username);
            return redisToken != null && token.equals(redisToken.toString());
            
        } catch (Exception e) {
            return false;
        }
    }
}