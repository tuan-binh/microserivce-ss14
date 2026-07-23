package com.example.identityservice.models.services.impl;

import com.example.identityservice.models.services.IRefreshTokenService;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RefreshTokenServiceImpl implements IRefreshTokenService {

    private final Map<String, String> tokenStore = new ConcurrentHashMap<>();

    @Override
    public String createRefreshToken(String username) {
        String token = UUID.randomUUID().toString();
        tokenStore.put(token, username);
        return token;
    }

    @Override
    public boolean validateRefreshToken(String token) {
        return tokenStore.containsKey(token);
    }

    @Override
    public String getUsernameFromRefreshToken(String token) {
        return tokenStore.get(token);
    }

    @Override
    public void deleteRefreshToken(String token) {
        tokenStore.remove(token);
    }
}
