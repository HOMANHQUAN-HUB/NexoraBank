package com.nexora.bank.customer_service.controller.userProfile;

import com.nexora.bank.customer_service.annotation.swagger.mapper.auth.PublicRegisterResponse;
import com.nexora.bank.customer_service.dto.auth.register.request.UserRegisterRequestDto;
import com.nexora.bank.customer_service.dto.auth.register.response.UserRegisterResponseDto;
import com.nexora.bank.customer_service.service.UserProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Tag(name = "User profile", description = "User profile management APIs")
@RestController
@RequestMapping("/api/v1/customer/profile")
@RequiredArgsConstructor
@Validated
public class UserProfileController {

    private final UserProfileService userProfileService;

    // [POST] /api/v1/customer/profile/register
    @Operation(summary = "User registration")
    @PublicRegisterResponse
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/register")
    public UserRegisterResponseDto registerUser(
            @RequestBody @Valid UserRegisterRequestDto requestDto) {
        return userProfileService.userRegister(requestDto);
    }
}
