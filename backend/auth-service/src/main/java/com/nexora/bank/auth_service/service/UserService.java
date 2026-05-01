package com.nexora.bank.auth_service.service;

import com.nexora.bank.auth_service.dto.auth.account.request.CreateAccountRequestDto;
import com.nexora.bank.auth_service.dto.auth.resetPassword.request.ResetPasswordRequestDto;
import com.nexora.bank.auth_service.dto.user.response.UserInfoResponseDto;

public interface UserService {

    UserInfoResponseDto getUserInfo(Long userId);

    void resetPassword(ResetPasswordRequestDto requestDto);
    void userRegister(CreateAccountRequestDto requestDto);
}
