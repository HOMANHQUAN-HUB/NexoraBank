package com.nexora.bank.auth_service.service;

import com.nexora.bank.auth_service.dto.auth.forgotPassword.request.ForgotPasswordRequestDto;
import com.nexora.bank.auth_service.dto.auth.login.request.LoginRequestDto;
import com.nexora.bank.auth_service.dto.auth.login.response.LoginResponseDto;
import com.nexora.bank.auth_service.dto.auth.refreshToken.request.RefreshTokenRequestDto;
import com.nexora.bank.auth_service.dto.auth.refreshToken.response.RefreshTokenResponseDto;

public interface AuthService {

    LoginResponseDto login(LoginRequestDto loginRequestDto);
    void logout(String authorizationHeader, Long userId);
    void forgotPassword(ForgotPasswordRequestDto requestDto);
    RefreshTokenResponseDto refresh(RefreshTokenRequestDto requestDto);
}
