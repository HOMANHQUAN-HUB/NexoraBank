package com.nexora.bank.auth_service.service;

import com.nexora.bank.auth_service.dto.auth.forgotPassword.request.ForgotPasswordRequestDto;
import com.nexora.bank.auth_service.dto.auth.resetPassword.ResetPasswordRequestDto;
import com.nexora.bank.auth_service.dto.auth.login.request.LoginRequestDto;
import com.nexora.bank.auth_service.dto.auth.login.response.LoginResponseDto;
import com.nexora.bank.auth_service.dto.auth.refreshToken.request.RefreshTokenRequestDto;
import com.nexora.bank.auth_service.dto.auth.refreshToken.response.RefreshTokenResponseDto;
import com.nexora.bank.auth_service.dto.auth.register.request.UserRegisterRequestDto;
import com.nexora.bank.auth_service.dto.auth.register.response.UserRegisterResponseDto;

public interface AuthService {

    LoginResponseDto login(LoginRequestDto loginRequestDto);
    UserRegisterResponseDto userRegister(UserRegisterRequestDto request);
    void logout(String authorizationHeader, Long userId);
    void forgotPassword(ForgotPasswordRequestDto requestDto);
    void resetPassword(ResetPasswordRequestDto requestDto);
    RefreshTokenResponseDto refresh(RefreshTokenRequestDto requestDto);
}
