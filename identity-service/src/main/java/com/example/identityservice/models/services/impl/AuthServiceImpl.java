package com.example.identityservice.models.services.impl;

import com.example.identityservice.exceptions.HttpBadRequestException;
import com.example.identityservice.models.constants.RoleName;
import com.example.identityservice.models.dtos.req.LoginReq;
import com.example.identityservice.models.dtos.req.RegisterReq;
import com.example.identityservice.models.dtos.res.JwtRes;
import com.example.identityservice.models.dtos.req.TokenRefreshReq;
import com.example.identityservice.models.dtos.res.TokenRefreshRes;
import com.example.identityservice.models.services.IRefreshTokenService;
import com.example.identityservice.models.entities.Role;
import com.example.identityservice.models.entities.User;
import com.example.identityservice.models.repositories.IUserRepository;
import com.example.identityservice.models.services.IAuthService;
import com.example.identityservice.models.services.IRoleService;
import com.example.identityservice.models.services.IRedisBlacklistService;
import com.example.identityservice.security.jwt.JwtUtils;
import com.example.identityservice.security.principal.MyUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements IAuthService
{
    private final IRoleService roleService;
    private final IUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final IRefreshTokenService refreshTokenService;
    private final IRedisBlacklistService redisBlacklistService;

    @Override
    public void register(RegisterReq req)
    {
        Set<Role> roles = new HashSet<>();
        roles.add(roleService.findByRoleName(RoleName.ROLE_USER));
        User user = User.builder()
                .fullName(req.getFullName())
                .username(req.getUsername())
                .password(passwordEncoder.encode(req.getPassword()))
                .roles(roles)
                .build();
        userRepository.save(user);
    }

    @Override
    public JwtRes login(LoginReq req)
    {
        Authentication authentication;
        try
        {
            authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword()));
        }
        catch (AuthenticationException e)
        {
            throw new HttpBadRequestException("Username or password is incorrect");
        }

        MyUserDetails userDetails = (MyUserDetails) authentication.getPrincipal();

        assert userDetails != null;
        String refreshToken = refreshTokenService.createRefreshToken(userDetails.getUsername());
        return JwtRes.builder()
                .accessToken(jwtUtils.generateToken(userDetails.getUsername(), userDetails.getAuthorities()))
                .refreshToken(refreshToken)
                .roles(userDetails.getAuthorities().stream().map(GrantedAuthority::getAuthority).collect(Collectors.toSet()))
                .build();
    }

    @Override
    public TokenRefreshRes refreshAccessToken(TokenRefreshReq req)
    {
        String requestRefreshToken = req.getRefreshToken();
        if (!refreshTokenService.validateRefreshToken(requestRefreshToken))
        {
            throw new HttpBadRequestException("Refresh token is not valid");
        }
        String username = refreshTokenService.getUsernameFromRefreshToken(requestRefreshToken);
        refreshTokenService.deleteRefreshToken(requestRefreshToken);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new HttpBadRequestException("User not found"));
        java.util.List<org.springframework.security.core.authority.SimpleGrantedAuthority> authorities = user.getRoles().stream()
                .map(role -> new org.springframework.security.core.authority.SimpleGrantedAuthority(role.getRoleName().toString()))
                .toList();
        String newAccessToken = jwtUtils.generateToken(username, authorities);
        String newRefreshToken = refreshTokenService.createRefreshToken(username);
        return TokenRefreshRes.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .build();
    }

    @Override
    public void logout(String authHeader)
    {
        if (authHeader == null || !authHeader.startsWith("Bearer "))
        {
            throw new HttpBadRequestException("Invalid authorization header");
        }
        String token = authHeader.substring(7);
        try
        {
            Date expiration = jwtUtils.extractExpiration(token);
            long remainingTime = expiration.getTime() - System.currentTimeMillis();
            if (remainingTime > 0)
            {
                redisBlacklistService.blacklistToken(token, remainingTime);
            }
        }
        catch (Exception e)
        {
            throw new HttpBadRequestException("Invalid token");
        }
    }

}