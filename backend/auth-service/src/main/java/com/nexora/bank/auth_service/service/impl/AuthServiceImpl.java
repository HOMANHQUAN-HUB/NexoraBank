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
import com.nexora.bank.auth_service.enums.Action;
import com.nexora.bank.auth_service.enums.AuditStatus;
import com.nexora.bank.auth_service.enums.Role;
import com.nexora.bank.auth_service.enums.UserStatus;
import com.nexora.bank.auth_service.exception.BadRequestException;
import com.nexora.bank.auth_service.exception.ResourceNotFoundException;
import com.nexora.bank.auth_service.exception.UnauthorizedException;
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
import com.nexora.bank.auth_service.service.helper.auth.register.CreateCompleteUserHelper;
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

    private final AuthenticationHelper authenticationHelper;
    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final JwtUtil jwtUtil;
    private final TokenBlacklistService tokenBlacklistService;
    private final CreateCompleteUserHelper createCompleteUserHelper;
    private final RefreshTokenService refreshTokenService;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final BCryptPasswordEncoder passwordEncoder;
    private final AuditLogService auditLogService;

    private void validateUserUniqueness(UserRegisterRequestDto request) {
        if (userRepository.existsByUsername(request.username()))
            throw new BadRequestException("Username already exists");
        if (userRepository.existsByEmail(request.email()))
            throw new BadRequestException("Email already exists");
        if (userProfileRepository.existsByPhone(request.phone()))
            throw new BadRequestException("Phone number already exists");
    }
    /**
     * Flow:
     * 1. Validates user credentials via Spring Security.
     * 2. Retrieves user information from database.
     * 3. Generates JWT token with user details and role.
     * 4. Returns login response with token and user info.
     *
     * @param loginRequestDto
     * @return
     */
    @Override
    @Transactional
    public LoginResponseDto login(LoginRequestDto loginRequestDto) {
        CustomUserDetails userDetails = authenticationHelper.authenticate(loginRequestDto);

        LocalDateTime lastLogin = LocalDateTime.now();
        userRepository.updateLastLoginAt(userDetails.getId(), lastLogin);

        String accessToken = jwtUtil.generateToken(userDetails);
        String refreshToken = jwtUtil.generateRefreshToken(userDetails);
        refreshTokenService.save(userDetails.getId(), refreshToken);

        auditLogService.log(Action.LOGIN, userDetails.getId(), AuditStatus.SUCCESSFUL, "User logged in successfully");

        return LoginResponseDto.builder()
                .id(userDetails.getId())
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .username(userDetails.getUsername())
                .role(userDetails.getRole())
                .lastLogin(lastLogin)
                .build();
    }

    @Override
    public void logout(String authorizationHeader, Long userId) {
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            String token = authorizationHeader.substring(7);
            tokenBlacklistService.blacklistToken(token);
        }

        refreshTokenService.delete(userId);
    }

    /**
     * Flow:
     * 1. Validate request uniqueness (username, email, phone).
     * 2. Create UserInfo, User, and default Cart.
     * 3. Publish event to send welcome email after transaction commits.
     * 4. Return response.
     *
     * @param request
     * @return
     */
    @Override
    @Transactional
    public UserRegisterResponseDto userRegister(UserRegisterRequestDto request) {
        validateUserUniqueness(request);

        createCompleteUserHelper.createUserWithCustomerRole(request);

        /*
        applicationEventPublisher.publishEvent(
                new UserRegisteredEvent(request.email(), request.username())
        );

         */

        log.info("User registered successfully: {}", request.username());

        return UserRegisterResponseDto.builder()
                .message("User registered successfully.")
                .username(request.username())
                .email(request.email())
                .role(Role.CUSTOMER)
                .userStatus(UserStatus.ACTIVE)
                .build();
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
