package org.example.mobileassignment.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final StringRedisTemplate redisTemplate;

    @Value("${jwt.refresh-expiration-ms}")
    private long refreshExpirationMs;

    private String tokenKey(String token) {
        return "refresh_token:" + token;
    }

    private String userKey(UUID userId) {
        return "user_refresh_token:" + userId;
    }

    public String createRefreshToken(UUID userId) {
        ValueOperations<String, String> ops = redisTemplate.opsForValue();

        String existingToken = ops.get(userKey(userId));
        if (existingToken != null) {
            redisTemplate.delete(tokenKey(existingToken));
        }

        String token = UUID.randomUUID().toString();

        ops.set(userKey(userId), token, refreshExpirationMs, TimeUnit.MILLISECONDS);
        ops.set(tokenKey(token), userId.toString(), refreshExpirationMs, TimeUnit.MILLISECONDS);

        return token;
    }

    public UUID validateAndGetUserId(String refreshToken) {
        ValueOperations<String, String> ops = redisTemplate.opsForValue();
        String userIdStr = ops.get(tokenKey(refreshToken));
        if (userIdStr == null) {
            return null;
        }
        return UUID.fromString(userIdStr);
    }

    public void deleteByToken(String refreshToken) {
        ValueOperations<String, String> ops = redisTemplate.opsForValue();
        String userIdStr = ops.get(tokenKey(refreshToken));
        if (userIdStr != null) {
            redisTemplate.delete(tokenKey(refreshToken));
            redisTemplate.delete(userKey(UUID.fromString(userIdStr)));
        }
    }

    public void deleteByUserId(UUID userId) {
        ValueOperations<String, String> ops = redisTemplate.opsForValue();
        String token = ops.get(userKey(userId));
        if (token != null) {
            redisTemplate.delete(userKey(userId));
            redisTemplate.delete(tokenKey(token));
        }
    }
}

