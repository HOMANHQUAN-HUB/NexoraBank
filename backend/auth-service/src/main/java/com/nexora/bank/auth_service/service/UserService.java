package com.nexora.bank.auth_service.service;

import com.nexora.bank.auth_service.dto.auth.account.request.CreateAccountRequestDto;
import com.nexora.bank.auth_service.dto.auth.resetPassword.request.ResetPasswordRequestDto;

public interface UserService {

    void resetPassword(ResetPasswordRequestDto requestDto);
    void userRegister(CreateAccountRequestDto requestDto);
}
