package com.nexora.bank.customer_service.service;

import com.nexora.bank.customer_service.dto.auth.register.request.UserRegisterRequestDto;
import com.nexora.bank.customer_service.dto.auth.register.response.UserRegisterResponseDto;

public interface UserProfileService {

    UserRegisterResponseDto userRegister(UserRegisterRequestDto request);
}
