package com.example.identityservice.models.dtos.req;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TokenRefreshReq {
    @NotBlank
    private String refreshToken;
}
