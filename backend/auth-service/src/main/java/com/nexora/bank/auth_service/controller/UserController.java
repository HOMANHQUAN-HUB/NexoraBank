package com.nexora.bank.auth_service.controller;

import com.nexora.bank.auth_service.dto.auth.account.request.CreateAccountRequestDto;
import com.nexora.bank.auth_service.dto.auth.resetPassword.request.ResetPasswordRequestDto;
import com.nexora.bank.auth_service.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "User", description = "User management APIs")
@RestController
@RequestMapping("/api/v1/auth/account")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // [POST] /api/v1/auth/account/register
    @Operation(summary = "User registration")
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/register")
    public void registerUser(
            @RequestBody @Valid CreateAccountRequestDto requestDto) {
        userService.userRegister(requestDto);
    }

    // [POST] /api/v1/auth/account/reset-password
    @Operation(summary = "Reset user's password")
    @PostMapping("/reset-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void resetPassword(@RequestBody @Valid ResetPasswordRequestDto requestDto) {
        userService.resetPassword(requestDto);
    }
}
