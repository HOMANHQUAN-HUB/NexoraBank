package com.nexora.bank.customer_service.service.impl;

import com.nexora.bank.customer_service.client.AuthServiceClient;
import com.nexora.bank.customer_service.client.dto.user.request.CreateAccountRequestDto;
import com.nexora.bank.customer_service.dto.auth.register.request.UserRegisterRequestDto;
import com.nexora.bank.customer_service.dto.auth.register.response.UserRegisterResponseDto;
import com.nexora.bank.customer_service.entity.userProfile.UserProfile;
import com.nexora.bank.customer_service.enums.auditLog.Action;
import com.nexora.bank.customer_service.enums.auditLog.AuditStatus;
import com.nexora.bank.customer_service.exception.BadRequestException;
import com.nexora.bank.customer_service.mapper.userProfile.UserProfileMapper;
import com.nexora.bank.customer_service.repository.userProfile.UserProfileRepository;
import com.nexora.bank.customer_service.service.AuditLogService;
import com.nexora.bank.customer_service.service.UserProfileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserProfileServiceImpl implements UserProfileService {

    private final AuditLogService auditLogService;
    private final AuthServiceClient authServiceClient;
    private final UserProfileMapper userProfileMapper;
    private final UserProfileRepository userProfileRepository;

    private void validateUserProfileUniqueness(UserRegisterRequestDto request) {
        if (userProfileRepository.existsByPhone(request.phone()))
            throw new BadRequestException("Phone number already exists");
    }

    @Override
    @Transactional
    public UserRegisterResponseDto userRegister(UserRegisterRequestDto requestDto) {
        try {
            validateUserProfileUniqueness(requestDto);

            UserProfile userProfile = userProfileMapper.toEntity(requestDto);
            userProfileRepository.save(userProfile);

            log.info("User Profile with ID: {} saved successfully", userProfile.getId());

            authServiceClient.registerUser(new CreateAccountRequestDto(
                    requestDto.username(),
                    requestDto.password(),
                    requestDto.email(),
                    userProfile.getId()
            ));

            return UserRegisterResponseDto.builder()
                    .message("User registered successfully")
                    .username(requestDto.username())
                    .email(requestDto.email())
                    .build();
        } catch (Exception e) {
            auditLogService.log(Action.REGISTER, null, AuditStatus.FAILED,
                    "Failed to register user account with username: " + requestDto.username());
            throw e;
        }
    }
}
