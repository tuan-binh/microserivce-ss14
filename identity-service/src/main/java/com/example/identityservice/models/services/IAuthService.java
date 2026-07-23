package com.example.identityservice.models.services;

import com.example.identityservice.models.dtos.req.LoginReq;
import com.example.identityservice.models.dtos.req.RegisterReq;
import com.example.identityservice.models.dtos.req.TokenRefreshReq;
import com.example.identityservice.models.dtos.res.JwtRes;
import com.example.identityservice.models.dtos.res.TokenRefreshRes;

public interface IAuthService {
    void register(RegisterReq req);
    JwtRes login(LoginReq req);
    TokenRefreshRes refreshAccessToken(TokenRefreshReq req);
    void logout(String authHeader);
}
