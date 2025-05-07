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
            redisTemplate.opsForValue().set("token:" + username, token, expiration, TimeUnit.SECONDS);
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
        JWTVerifier verifier = JWT.require(Algorithm.HMAC256(secret))
                .withIssuer("auth-service")
                .build();

        DecodedJWT jwt = verifier.verify(token);

        // 验证令牌是否在Redis中（是否被撤销）
        String username = jwt.getClaim("username").asString();
        if (username != null) {
            Object storedToken = redisTemplate.opsForValue().get("token:" + username);
            if (storedToken == null || !token.equals(storedToken.toString())) {
                throw new JWTVerificationException("令牌已被撤销或不存在");
            }
        }

        return jwt;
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
}