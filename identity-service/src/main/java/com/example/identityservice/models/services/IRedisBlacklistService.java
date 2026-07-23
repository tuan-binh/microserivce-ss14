package com.example.identityservice.models.services;

public interface IRedisBlacklistService {
    void blacklistToken(String token, long expirationTimeInMillis);
    boolean isTokenBlacklisted(String token);
}
