package com.example.demo.Security.JWT;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTCreator;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;

import java.util.Calendar;
import java.util.Date;
import java.util.Map;

@Slf4j
@Component
public class JwtUtils {

    @Value("${jwt.secret:token}")
    private String secret;

    @Value("${jwt.expiration:604800000}") // Default 7 days in milliseconds
    private long expiration;

    public String getToken(Map<String, Object> map) {
        // Set expiration time
        Calendar date = Calendar.getInstance();
        date.add(Calendar.MILLISECOND, (int)expiration);

        // JWT builder
        JWTCreator.Builder builder = JWT.create();

        // Add claims
        map.forEach((k, v) -> {
            if (v instanceof String) {
                builder.withClaim(k, (String) v);
            } else if (v instanceof Integer) {
                builder.withClaim(k, (Integer) v);
            } else if (v instanceof Long) {
                builder.withClaim(k, (Long) v);
            } else if (v instanceof Boolean) {
                builder.withClaim(k, (Boolean) v);
            }
        });

        // Set expiration and sign
        String token = builder.withExpiresAt(date.getTime())
                .sign(Algorithm.HMAC256(secret));
        return token;
    }

    // Verify token
    public DecodedJWT verify(String token) {
        try {
            return JWT.require(Algorithm.HMAC256(secret)).build().verify(token);
        } catch (JWTVerificationException e) {
            log.error("JWT verification failed: {}", e.getMessage());
            throw e;
        }
    }
}