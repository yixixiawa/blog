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
import java.util.HashMap;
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
     * 生成JWT令牌并存储到Redis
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
            if (value != null) { // Add null check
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

        // 关键修改：强制将token存储到Redis
        if (claims.containsKey("username") && claims.get("username") != null) {
            String username = claims.get("username").toString();
            try {
                redisTemplate.opsForValue().set("token:" + username, token, expiration, TimeUnit.SECONDS);
                System.out.println("Token successfully stored in Redis for user: " + username);
            } catch (Exception e) {
                // Redis存储失败时抛出异常，不允许生成无效token
                System.err.println("Failed to store token in Redis: " + e.getMessage());
                throw new RuntimeException("Token storage failed", e);
            }
        }

        return token;
    }

    /**
     * 为用户生成简单的JWT token（简化方法）
     */
    public String generateToken(String username) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("username", username);
        return getToken(claims);
    }

    /**
     * 验证JWT令牌并与Redis中存储的token进行比较
     *
     * @param token JWT令牌
     * @return 解码后的JWT
     * @throws JWTVerificationException 如果令牌无效
     */
    public DecodedJWT verify(String token) throws JWTVerificationException {
        try {
            // 首先验证JWT签名和过期时间
            JWTVerifier verifier = JWT.require(Algorithm.HMAC256(secret))
                    .withIssuer("auth-service")
                    .build();
            DecodedJWT jwt = verifier.verify(token);

            // 关键修改：验证token是否与Redis中存储的一致
            String username = jwt.getClaim("username").asString();
            if (username != null) {
                try {
                    Object storedToken = redisTemplate.opsForValue().get("token:" + username);

                    if (storedToken == null) {
                        System.err.println("Token not found in Redis for user: " + username);
                        throw new JWTVerificationException("Token not found in Redis - possibly logged out");
                    }

                    if (!token.equals(storedToken.toString())) {
                        System.err.println("Token mismatch for user: " + username);
                        throw new JWTVerificationException("Token mismatch - invalid token");
                    }

                    System.out.println("Token validation successful for user: " + username);
                    return jwt;

                } catch (Exception e) {
                    if (e instanceof JWTVerificationException) {
                        throw e;
                    }
                    // Redis连接问题时的降级处理
                    System.err.println("Redis connection error during token validation: " + e.getMessage());
                    throw new JWTVerificationException("Token validation failed due to Redis error");
                }
            }

            return jwt;
        } catch (JWTVerificationException e) {
            throw e;
        }
    }

    /**
     * 简单的token验证方法（返回boolean）
     */
    public boolean validateToken(String token) {
        try {
            verify(token);
            return true;
        } catch (JWTVerificationException e) {
            System.err.println("Token validation failed: " + e.getMessage());
            return false;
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
     * 从Redis中删除token（用于登出）
     */
    public boolean removeTokenFromRedis(String username) {
        try {
            redisTemplate.delete("token:" + username);
            System.out.println("Token removed from Redis for user: " + username);
            return true;
        } catch (Exception e) {
            System.err
                    .println("Failed to remove token from Redis for user: " + username + ", error: " + e.getMessage());
            return false;
        }
    }
}