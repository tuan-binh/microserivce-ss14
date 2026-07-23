package com.example.identityservice.models.services;

public interface IRefreshTokenService {
    String createRefreshToken(String username);
    boolean validateRefreshToken(String token);
    String getUsernameFromRefreshToken(String token);
    void deleteRefreshToken(String token);
}
