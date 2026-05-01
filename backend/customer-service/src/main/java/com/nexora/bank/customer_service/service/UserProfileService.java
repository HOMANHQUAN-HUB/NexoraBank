package com.nexora.bank.customer_service.service;

import com.nexora.bank.customer_service.dto.user.request.UserRegisterRequestDto;
import com.nexora.bank.customer_service.dto.user.response.UserRegisterResponseDto;

public interface UserProfileService {

    UserRegisterResponseDto userRegister(UserRegisterRequestDto request);
}
