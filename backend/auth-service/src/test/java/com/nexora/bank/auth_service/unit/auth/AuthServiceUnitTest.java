package com.nexora.bank.auth_service.unit.auth;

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
import com.nexora.bank.auth_service.service.helper.auth.login.AuthenticationHelper;
import com.nexora.bank.auth_service.service.impl.AuthServiceImpl;
import com.nexora.bank.auth_service.support.fixture.auth.AuthFixture;
import com.nexora.bank.auth_service.support.fixture.userDetails.CustomUserDetailsFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.BDDAssertions.within;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Auth Service Unit Tests")
public class AuthServiceUnitTest {

    private UserProjection userProjection;
    private LocalDateTime lastLogin;
    private String accessToken;
    private String refreshToken;
    private String newAccessToken;
    private Long userId;

    @InjectMocks
    private AuthServiceImpl authService;

    @Mock
    private AuditLogService auditLogService;

    @Mock
    private AuthenticationHelper authenticationHelper;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private RefreshTokenService refreshTokenService;

    @Mock
    private TokenBlacklistService tokenBlacklistService;

    @Mock
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        userProjection = mock(UserProjection.class);
        lastLogin = LocalDateTime.now();
        accessToken = "access-token";
        refreshToken = "refresh-token";
        newAccessToken = "new-access-token";
        userId = 1L;
    }

    @Nested
    @DisplayName("Login Tests")
    class LoginTests {

        @Test
        @DisplayName("Valid Credentials")
        void login_shouldReturnTokens_whenCredentialsValid() {
            // GIVEN
            LoginRequestDto requestDto = AuthFixture.buildLoginRequest();
            CustomUserDetails userDetails = CustomUserDetailsFixture.buildUserDetails();

            when(authenticationHelper.authenticate(requestDto)).thenReturn(userDetails);
            when(jwtUtil.generateToken(userDetails)).thenReturn(accessToken);
            when(jwtUtil.generateRefreshToken(userDetails)).thenReturn(refreshToken);

            // WHEN
            LoginResponseDto responseDto = authService.login(requestDto);

            // THEN
            assertThat(responseDto.id()).isEqualTo(userDetails.getId());
            assertThat(responseDto.accessToken()).isEqualTo(accessToken);
            assertThat(responseDto.refreshToken()).isEqualTo(refreshToken);
            assertThat(responseDto.username()).isEqualTo(userDetails.getUsername());
            assertThat(responseDto.role()).isEqualTo(userDetails.getRole());
            assertThat(responseDto.lastLogin()).isCloseTo(lastLogin, within(1, ChronoUnit.SECONDS));

            verify(userRepository).updateLastLoginAt(eq(userDetails.getId()), any(LocalDateTime.class));
            verify(refreshTokenService).save(eq(userDetails.getId()), eq(refreshToken));
            verify(auditLogService).log(
                    eq(Action.LOGIN),
                    eq(userDetails.getId()),
                    eq(AuditStatus.SUCCESSFUL),
                    eq("Logged in successfully with username: " + userDetails.getUsername())
            );
        }

        @Test
        @DisplayName("Invalid Credentials")
        void login_shouldThrowException_whenCredentialsInvalid() {
            // GIVEN
            LoginRequestDto requestDto = AuthFixture.buildLoginRequest();

            when(authenticationHelper.authenticate(requestDto))
                    .thenThrow(new UnauthorizedException("Invalid username or password"));

            // WHEN & THEN
            assertThatThrownBy(() -> authService.login(requestDto))
                    .isInstanceOf(UnauthorizedException.class)
                    .hasMessage("Invalid username or password");

            verifyNoInteractions(jwtUtil, refreshTokenService);
            verify(auditLogService).log(
                    eq(Action.LOGIN),
                    eq(null),
                    eq(AuditStatus.FAILED),
                    eq("Failed to login with username: " + requestDto.username())
            );
        }
    }

    @Nested
    @DisplayName("Logout Tests")
    class LogoutTests {

        @Test
        @DisplayName("Logout with valid token")
        void logout_shouldReturnNoContent_whenTokenValid() {
            // GIVEN
            String token = accessToken;
            String authorizationHeader = "Bearer " + token;

            // WHEN
            authService.logout(authorizationHeader, userId);

            // THEN
            verify(tokenBlacklistService).blacklistToken(token);
            verify(refreshTokenService).delete(userId);
        }
    }

    @Nested
    @DisplayName("Refresh Token Tests")
    class RefreshTokenTests {

        @Test
        @DisplayName("Refresh token with valid previous access token")
        void refresh_shouldReturnNewToken_whenPreviousTokenValid() {
            // GIVEN
            RefreshTokenRequestDto requestDto = AuthFixture.buildRefreshTokenRequest();

            when(jwtUtil.isTokenValid(refreshToken)).thenReturn(true);
            when(jwtUtil.extractUserId(refreshToken)).thenReturn(userId);
            when(refreshTokenService.isValid(userId, refreshToken)).thenReturn(true);
            when(userRepository.findProjectionById(userId)).thenReturn(Optional.of(userProjection));
            when(jwtUtil.generateToken(any(CustomUserDetails.class))).thenReturn(newAccessToken);

            // WHEN
            RefreshTokenResponseDto responseDto = authService.refresh(requestDto);

            // THEN
            assertThat(responseDto.accessToken()).isEqualTo(newAccessToken);

            verify(jwtUtil).isTokenValid(refreshToken);
            verify(jwtUtil).extractUserId(refreshToken);
            verify(refreshTokenService).isValid(userId, refreshToken);
            verify(jwtUtil).generateToken(any(CustomUserDetails.class));
        }
    }
}