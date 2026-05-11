package com.nexora.bank.auth_service.support.fixture.auth;

import com.nexora.bank.auth_service.dto.auth.login.request.LoginRequestDto;
import com.nexora.bank.auth_service.dto.auth.refreshToken.request.RefreshTokenRequestDto;
import com.nexora.bank.auth_service.dto.auth.refreshToken.response.RefreshTokenResponseDto;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class AuthFixture {

    public static LoginRequestDto buildLoginRequest() {
        return LoginRequestDto.builder()
                .username("user123")
                .password("password123")
                .build();
    }

    public static RefreshTokenRequestDto buildRefreshTokenRequest() {
        return RefreshTokenRequestDto.builder()
                .refreshToken("refresh-token")
                .build();
    }
}
