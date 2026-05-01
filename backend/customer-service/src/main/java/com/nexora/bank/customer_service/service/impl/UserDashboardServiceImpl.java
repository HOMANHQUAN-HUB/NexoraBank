package com.nexora.bank.customer_service.service.impl;

import com.nexora.bank.customer_service.client.AuthServiceClient;
import com.nexora.bank.customer_service.client.dto.user.response.UserInfoResponseDto;
import com.nexora.bank.customer_service.dto.user.response.UserDashboardResponseDto;
import com.nexora.bank.customer_service.entity.user.UserProfile;
import com.nexora.bank.customer_service.exception.ResourceNotFoundException;
import com.nexora.bank.customer_service.repository.userProfile.UserProfileRepository;
import com.nexora.bank.customer_service.service.UserDashboardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserDashboardServiceImpl implements UserDashboardService {

    private final AuthServiceClient authServiceClient;
    private final UserProfileRepository userProfileRepository;

    private UserDashboardResponseDto toResponseDto(UserInfoResponseDto userInfoResponseDto, UserProfile userProfile) {
        return UserDashboardResponseDto.builder()
                .givenName(userProfile.getGivenName())
                .surname(userProfile.getSurname())
                .dateOfBirth(userProfile.getDateOfBirth())
                .phone(userProfile.getPhone())
                .address(userProfile.getAddress())
                .gender(userProfile.getGender())
                .username(userInfoResponseDto.username())
                .email(userInfoResponseDto.email())
                .userStatus(userInfoResponseDto.userStatus())
                .role(userInfoResponseDto.role())
                .lastLogin(userInfoResponseDto.lastLogin())
                .build();
    }

    @Transactional(readOnly = true)
    public UserDashboardResponseDto getUserDashboard(Long userId) {
        UserProfile userProfile = userProfileRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("UserProfile not found"));
        UserInfoResponseDto userInfoResponseDto = authServiceClient.getUserInfo(userId);

        return toResponseDto(userInfoResponseDto, userProfile);
    }
}
