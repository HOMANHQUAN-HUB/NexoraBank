package com.nexora.bank.auth_service.integration.auth;

import com.nexora.bank.auth_service.dto.auth.login.request.LoginRequestDto;
import com.nexora.bank.auth_service.exception.UnauthorizedException;
import com.nexora.bank.auth_service.projection.user.UserProjection;
import com.nexora.bank.auth_service.repository.user.UserRepository;
import com.nexora.bank.auth_service.security.jwt.JwtUtil;
import com.nexora.bank.auth_service.security.jwt.RefreshTokenService;
import com.nexora.bank.auth_service.security.jwt.TokenBlacklistService;
import com.nexora.bank.auth_service.security.userDetails.CustomUserDetails;
import com.nexora.bank.auth_service.service.helper.auth.login.AuthenticationHelper;
import com.nexora.bank.auth_service.support.fixture.auth.AuthFixture;
import com.nexora.bank.auth_service.support.fixture.userDetails.CustomUserDetailsFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class AuthServiceIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private RefreshTokenService refreshTokenService;

    @MockitoBean
    private TokenBlacklistService tokenBlacklistService;

    @MockitoBean
    private AuthenticationHelper authenticationHelper;

    @MockitoBean
    private JwtUtil jwtUtil;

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
        void login_shouldReturn200_whenCredentialsValid() throws Exception {
            // GIVEN
            LoginRequestDto requestDto = AuthFixture.buildLoginRequest();
            CustomUserDetails userDetails = CustomUserDetailsFixture.buildUserDetails();

            when(authenticationHelper.authenticate(requestDto)).thenReturn(userDetails);
            when(jwtUtil.generateToken(userDetails)).thenReturn(accessToken);
            when(jwtUtil.generateRefreshToken(userDetails)).thenReturn(refreshToken);

            // WHEN & THEN
            mockMvc.perform(post("/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requestDto)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.accessToken").isNotEmpty())
                    .andExpect(jsonPath("$.refreshToken").isNotEmpty())
                    .andExpect(jsonPath("$.username").isNotEmpty())
                    .andExpect(jsonPath("$.resetRequired").value(false))
                    .andExpect(jsonPath("$.id").isNotEmpty())
                    .andExpect(jsonPath("$.lastLogin").isNotEmpty());
        }

        @Test
        @DisplayName("Invalid Credentials")
        void login_shouldReturn401_whenCredentialsInvalid() throws Exception {
            // GIVEN
            LoginRequestDto requestDto = AuthFixture.buildLoginRequest();

            when(authenticationHelper.authenticate(requestDto))
                    .thenThrow(new UnauthorizedException("Invalid username or password"));

            // WHEN & THEN
            mockMvc.perform(post("/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requestDto)))
                    .andExpect(status().isUnauthorized());
        }
    }
}
