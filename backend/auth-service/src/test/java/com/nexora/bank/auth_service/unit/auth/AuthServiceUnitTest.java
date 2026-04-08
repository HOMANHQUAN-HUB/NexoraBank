package com.nexora.bank.auth_service.unit.auth;

import com.nexora.bank.auth_service.dto.auth.login.request.LoginRequestDto;
import com.nexora.bank.auth_service.dto.auth.login.response.LoginResponseDto;
import com.nexora.bank.auth_service.exception.UnauthorizedException;
import com.nexora.bank.auth_service.projection.UserProjection;
import com.nexora.bank.auth_service.repository.UserRepository;
import com.nexora.bank.auth_service.security.jwt.JwtUtil;
import com.nexora.bank.auth_service.security.jwt.RefreshTokenService;
import com.nexora.bank.auth_service.security.jwt.TokenBlacklistService;
import com.nexora.bank.auth_service.security.userDetails.CustomUserDetails;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Auth Service Unit Tests")
public class AuthServiceUnitTest {

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private AuthenticationHelper authenticationHelper;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RefreshTokenService refreshTokenService;

    @Mock
    private TokenBlacklistService tokenBlacklistService;

    @InjectMocks
    private AuthServiceImpl authService;

    private UserProjection userProjection;
    private String accessToken;
    private String refreshToken;

    @BeforeEach
    void setUp() {
        userProjection = mock(UserProjection.class);
        accessToken = "access-token";
        refreshToken = "refresh-token";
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
            assertThat(responseDto.accessToken()).isEqualTo(accessToken);
            assertThat(responseDto.refreshToken()).isEqualTo(refreshToken);
            assertThat(responseDto.id()).isEqualTo(userDetails.getId());
            assertThat(responseDto.username()).isEqualTo(userDetails.getUsername());
            assertThat(responseDto.lastLogin()).isNotNull();

            verify(userRepository).updateLastLoginAt(eq(userDetails.getId()), any(LocalDateTime.class));
            verify(refreshTokenService).save(eq(userDetails.getId()), eq(refreshToken));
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
        }
    }
}