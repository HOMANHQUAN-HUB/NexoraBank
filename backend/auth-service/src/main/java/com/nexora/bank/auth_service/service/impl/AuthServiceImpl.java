package com.nexora.bank.auth_service.service.impl;

import com.nexora.bank.auth_service.dto.auth.forgotPassword.request.ForgotPasswordRequestDto;
import com.nexora.bank.auth_service.dto.auth.login.request.LoginRequestDto;
import com.nexora.bank.auth_service.dto.auth.login.response.LoginResponseDto;
import com.nexora.bank.auth_service.dto.auth.refreshToken.request.RefreshTokenRequestDto;
import com.nexora.bank.auth_service.dto.auth.refreshToken.response.RefreshTokenResponseDto;
import com.nexora.bank.auth_service.enums.auditLog.Action;
import com.nexora.bank.auth_service.enums.auditLog.AuditStatus;
import com.nexora.bank.auth_service.exception.UnauthorizedException;
import com.nexora.bank.auth_service.projection.user.UserProjection;
import com.nexora.bank.auth_service.repository.user.UserRepository;
import com.nexora.bank.auth_service.security.jwt.JwtUtil;
import com.nexora.bank.auth_service.security.jwt.RefreshTokenService;
import com.nexora.bank.auth_service.security.jwt.TokenBlacklistService;
import com.nexora.bank.auth_service.security.userDetails.CustomUserDetails;
import com.nexora.bank.auth_service.service.AuditLogService;
import com.nexora.bank.auth_service.service.AuthService;
import com.nexora.bank.auth_service.service.helper.auth.login.AuthenticationHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final AuditLogService auditLogService;
    private final AuthenticationHelper authenticationHelper;
    private final JwtUtil jwtUtil;
    private final RefreshTokenService refreshTokenService;
    private final TokenBlacklistService tokenBlacklistService;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public LoginResponseDto login(LoginRequestDto requestDto) {
        try {
            CustomUserDetails userDetails = authenticationHelper.authenticate(requestDto);

            LocalDateTime lastLogin = LocalDateTime.now();
            userRepository.updateLastLoginAt(userDetails.getId(), lastLogin);

            String accessToken = jwtUtil.generateToken(userDetails);
            String refreshToken = jwtUtil.generateRefreshToken(userDetails);
            refreshTokenService.save(userDetails.getId(), refreshToken);

            auditLogService.log(Action.LOGIN, userDetails.getId(), AuditStatus.SUCCESSFUL,
                    "Logged in successfully with username: " + userDetails.getUsername());

            return LoginResponseDto.builder()
                    .id(userDetails.getId())
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .username(userDetails.getUsername())
                    .role(userDetails.getRole())
                    .lastLogin(lastLogin)
                    .build();
        } catch (Exception e) {
            auditLogService.log(Action.LOGIN, null, AuditStatus.FAILED,
                    "Failed to login with username: " + requestDto.username());
            throw e;
        }
    }

    @Override
    public void logout(String authorizationHeader, Long userId) {
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            String token = authorizationHeader.substring(7);
            tokenBlacklistService.blacklistToken(token);
        }

        refreshTokenService.delete(userId);
    }

    @Override
    public void forgotPassword(ForgotPasswordRequestDto requestDto) {
    }

    @Override
    public RefreshTokenResponseDto refresh(RefreshTokenRequestDto requestDto) {
        String refreshToken = requestDto.refreshToken();

        if (!jwtUtil.isTokenValid(refreshToken)) {
            throw new UnauthorizedException("Refresh token expired or invalid");
        }

        Long userId = jwtUtil.extractUserId(refreshToken);

        if (!refreshTokenService.isValid(userId, refreshToken)) {
            throw new UnauthorizedException("Refresh token not recognized");
        }

        UserProjection userProjection = userRepository.findProjectionById(userId)
                .orElseThrow(() -> new UnauthorizedException("User not found"));

        CustomUserDetails userDetails = CustomUserDetails.from(userProjection);
        String newAccessToken = jwtUtil.generateToken(userDetails);

        return RefreshTokenResponseDto.builder()
                .accessToken(newAccessToken)
                .build();
    }
}
