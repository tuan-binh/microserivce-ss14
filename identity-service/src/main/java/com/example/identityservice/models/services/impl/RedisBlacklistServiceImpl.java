package com.example.identityservice.models.services.impl;

import com.example.identityservice.models.services.IRedisBlacklistService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RedisBlacklistServiceImpl implements IRedisBlacklistService {

    private final StringRedisTemplate redisTemplate;
    private static final String BLACKLIST_KEY_PREFIX = "jwt:blacklist:";

    @Override
    public void blacklistToken(String token, long expirationTimeInMillis) {
        String key = BLACKLIST_KEY_PREFIX + token;
        if (expirationTimeInMillis > 0) {
            redisTemplate.opsForValue().set(key, "blacklisted", java.time.Duration.ofMillis(expirationTimeInMillis));
        }
    }

    @Override
    public boolean isTokenBlacklisted(String token) {
        String key = BLACKLIST_KEY_PREFIX + token;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }
}
