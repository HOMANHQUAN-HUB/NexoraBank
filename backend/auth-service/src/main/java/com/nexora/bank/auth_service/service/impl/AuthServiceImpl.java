package com.nexora.bank.auth_service.service.impl;

import com.nexora.bank.auth_service.dto.auth.forgotPassword.request.ForgotPasswordRequestDto;
import com.nexora.bank.auth_service.dto.auth.resetPassword.ResetPasswordRequestDto;
import com.nexora.bank.auth_service.dto.auth.login.request.LoginRequestDto;
import com.nexora.bank.auth_service.dto.auth.login.response.LoginResponseDto;
import com.nexora.bank.auth_service.dto.auth.refreshToken.request.RefreshTokenRequestDto;
import com.nexora.bank.auth_service.dto.auth.refreshToken.response.RefreshTokenResponseDto;
import com.nexora.bank.auth_service.dto.auth.register.request.UserRegisterRequestDto;
import com.nexora.bank.auth_service.dto.auth.register.response.UserRegisterResponseDto;
import com.nexora.bank.auth_service.entity.User;
import com.nexora.bank.auth_service.entity.UserProfile;
import com.nexora.bank.auth_service.enums.Action;
import com.nexora.bank.auth_service.enums.AuditStatus;
import com.nexora.bank.auth_service.enums.Role;
import com.nexora.bank.auth_service.event.register.UserRegisteredEvent;
import com.nexora.bank.auth_service.exception.BadRequestException;
import com.nexora.bank.auth_service.exception.ResourceNotFoundException;
import com.nexora.bank.auth_service.exception.UnauthorizedException;
import com.nexora.bank.auth_service.mapper.UserMapper;
import com.nexora.bank.auth_service.mapper.UserProfileMapper;
import com.nexora.bank.auth_service.projection.UserProjection;
import com.nexora.bank.auth_service.repository.UserProfileRepository;
import com.nexora.bank.auth_service.repository.UserRepository;
import com.nexora.bank.auth_service.security.jwt.JwtUtil;
import com.nexora.bank.auth_service.security.jwt.RefreshTokenService;
import com.nexora.bank.auth_service.security.jwt.TokenBlacklistService;
import com.nexora.bank.auth_service.security.userDetails.CustomUserDetails;
import com.nexora.bank.auth_service.service.AuditLogService;
import com.nexora.bank.auth_service.service.AuthService;
import com.nexora.bank.auth_service.service.helper.auth.login.AuthenticationHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final ApplicationEventPublisher applicationEventPublisher;
    private final AuditLogService auditLogService;
    private final AuthenticationHelper authenticationHelper;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final RefreshTokenService refreshTokenService;
    private final TokenBlacklistService tokenBlacklistService;
    private final UserMapper userMapper;
    private final UserRepository userRepository;
    private final UserProfileMapper userProfileMapper;
    private final UserProfileRepository userProfileRepository;

    private void validateUserUniqueness(UserRegisterRequestDto request) {
        if (userRepository.existsByUsername(request.username()))
            throw new BadRequestException("Username already exists");
        if (userRepository.existsByEmail(request.email()))
            throw new BadRequestException("Email already exists");
        if (userProfileRepository.existsByPhone(request.phone()))
            throw new BadRequestException("Phone number already exists");
    }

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
    @Transactional
    public UserRegisterResponseDto userRegister(UserRegisterRequestDto requestDto) {
        try {
            validateUserUniqueness(requestDto);

            UserProfile userProfile = userProfileMapper.toEntity(requestDto);
            userProfileRepository.save(userProfile);

            log.info("User Profile with ID: {} saved successfully", userProfile.getId());

            User user = userMapper.toEntity(requestDto);
            user.setPassword(passwordEncoder.encode(requestDto.password()));
            user.setRole(Role.CUSTOMER);
            user.setUserProfile(userProfile);
            userRepository.save(user);

            log.info("User with ID: {} & role {} saved successfully.", user.getId(), user.getRole());

            auditLogService.log(Action.REGISTER, user.getId(), AuditStatus.SUCCESSFUL,
                    "Registered account successfully for user with username: " + requestDto.username());

            applicationEventPublisher.publishEvent(
                    new UserRegisteredEvent(user.getEmail(), user.getUsername())
            );

            return UserRegisterResponseDto.builder()
                    .message("User registered successfully.")
                    .username(user.getUsername())
                    .email(user.getEmail())
                    .role(user.getRole())
                    .userStatus(user.getUserStatus())
                    .build();
        } catch (Exception e) {
            auditLogService.log(Action.REGISTER, null, AuditStatus.FAILED,
                    "Failed to register user account with username: " + requestDto.username());
            throw e;
        }
    }

    @Override
    public void forgotPassword(ForgotPasswordRequestDto requestDto) {
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequestDto requestDto) {
        User user = userRepository.findByEmail(requestDto.email())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        user.setNewPassword(passwordEncoder.encode(requestDto.newPassword()));

        userRepository.save(user);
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
