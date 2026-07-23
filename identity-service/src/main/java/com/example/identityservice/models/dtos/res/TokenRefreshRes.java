package com.example.identityservice.models.dtos.res;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TokenRefreshRes {
    private String accessToken;
    private String refreshToken;
    @Builder.Default
    private final String type = "Bearer";
}
