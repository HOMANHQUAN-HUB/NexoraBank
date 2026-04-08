package com.nexora.bank.auth_service.controller;

import com.nexora.bank.auth_service.annotation.swagger.auth.ProtectedLogoutResponse;
import com.nexora.bank.auth_service.annotation.swagger.auth.PublicLoginResponse;
import com.nexora.bank.auth_service.annotation.swagger.auth.PublicRegisterResponse;
import com.nexora.bank.auth_service.dto.auth.forgotPassword.request.ForgotPasswordRequestDto;
import com.nexora.bank.auth_service.dto.auth.resetPassword.ResetPasswordRequestDto;
import com.nexora.bank.auth_service.dto.auth.login.request.LoginRequestDto;
import com.nexora.bank.auth_service.dto.auth.login.response.LoginResponseDto;
import com.nexora.bank.auth_service.dto.auth.refreshToken.request.RefreshTokenRequestDto;
import com.nexora.bank.auth_service.dto.auth.refreshToken.response.RefreshTokenResponseDto;
import com.nexora.bank.auth_service.dto.auth.register.request.UserRegisterRequestDto;
import com.nexora.bank.auth_service.dto.auth.register.response.UserRegisterResponseDto;
import com.nexora.bank.auth_service.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Authentication", description = "Authentication APIs")
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    // [POST] /api/v1/auth/login
    @Operation(summary = "User login")
    @PublicLoginResponse
    @PostMapping("/login")
    public LoginResponseDto login(@RequestBody @Valid LoginRequestDto requestDto) {
        return authService.login(requestDto);
    }

    // [POST] /api/v1/auth/register/user
    @Operation(summary = "User registration")
    @PublicRegisterResponse
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/register/user")
    public UserRegisterResponseDto registerUser(
            @RequestBody @Valid UserRegisterRequestDto requestDto) {
        return authService.userRegister(requestDto);
    }

    // [POST] /api/v1/auth/logout
    @Operation(summary = "User logout")
    @ProtectedLogoutResponse
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PostMapping("/logout")
    public void logout(
            HttpServletRequest request,
            @AuthenticationPrincipal(expression = "id") Long userId
    ) {
        authService.logout(request.getHeader("Authorization"), userId);
    }

    // [POST] /api/v1/auth/forgot-password
    @Operation(summary = "Send reset password link to user's email")
    @PostMapping("/forgot-password")
    public void forgotPassword(@RequestBody @Valid ForgotPasswordRequestDto requestDto) {
        authService.forgotPassword(requestDto);
    }

    // [POST] /api/v1/auth/reset-password
    @Operation(summary = "Reset user's password")
    @PostMapping("/reset-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void resetPassword(@RequestBody @Valid ResetPasswordRequestDto requestDto) {
        authService.resetPassword(requestDto);
    }

    // [POST] /api/v1/auth/refresh-token
    @Operation(summary = "Refresh access token")
    @PostMapping("/refresh-token")
    public RefreshTokenResponseDto refresh(@RequestBody @Valid RefreshTokenRequestDto requestDto) {
        return authService.refresh(requestDto);
    }
}
