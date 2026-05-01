package com.nexora.bank.auth_service.service.impl;

import com.nexora.bank.auth_service.dto.auth.account.request.CreateAccountRequestDto;
import com.nexora.bank.auth_service.dto.auth.resetPassword.request.ResetPasswordRequestDto;
import com.nexora.bank.auth_service.dto.user.response.UserInfoResponseDto;
import com.nexora.bank.auth_service.entity.user.User;
import com.nexora.bank.auth_service.enums.auditLog.Action;
import com.nexora.bank.auth_service.enums.auditLog.AuditStatus;
import com.nexora.bank.auth_service.enums.user.Role;
import com.nexora.bank.auth_service.event.register.UserRegisteredEvent;
import com.nexora.bank.auth_service.exception.BadRequestException;
import com.nexora.bank.auth_service.exception.ResourceNotFoundException;
import com.nexora.bank.auth_service.mapper.user.UserMapper;
import com.nexora.bank.auth_service.projection.user.UserProjection;
import com.nexora.bank.auth_service.repository.user.UserRepository;
import com.nexora.bank.auth_service.service.AuditLogService;
import com.nexora.bank.auth_service.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final ApplicationEventPublisher applicationEventPublisher;
    private final AuditLogService auditLogService;
    private final BCryptPasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final UserRepository userRepository;

    private void validateUserUniqueness(CreateAccountRequestDto requestDto) {
        if (userRepository.existsByUsername(requestDto.username()))
            throw new BadRequestException("Username already exists");
        if (userRepository.existsByEmail(requestDto.email()))
            throw new BadRequestException("Email already exists");
    }

    private UserProjection findUserProjectionById(Long userId) {
        return userRepository.findProjectionById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    @Override
    @Transactional(readOnly = true)
    public UserInfoResponseDto getUserInfo(Long userId) {
        return userMapper.projectionToDto(findUserProjectionById(userId));
    }

    @Override
    @Transactional
    public void userRegister(CreateAccountRequestDto requestDto) {
        try {
            validateUserUniqueness(requestDto);

            User user = userMapper.toEntity(requestDto);
            user.setPassword(passwordEncoder.encode(requestDto.password()));
            user.setRole(Role.CUSTOMER);
            user.setUserProfileId(requestDto.userProfileId());
            userRepository.save(user);

            log.info("User with ID: {} & role {} saved successfully.", user.getId(), user.getRole());

            auditLogService.log(Action.REGISTER, user.getId(), AuditStatus.SUCCESSFUL,
                    "Registered account successfully for user with username: " + requestDto.username());

            applicationEventPublisher.publishEvent(
                    new UserRegisteredEvent(user.getEmail(), user.getUsername())
            );
        } catch (Exception e) {
            auditLogService.log(Action.REGISTER, null, AuditStatus.FAILED,
                    "Failed to register user account with username: " + requestDto.username());
            throw e;
        }
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequestDto requestDto) {
        User user = userRepository.findByEmail(requestDto.email())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        user.setPassword(passwordEncoder.encode(requestDto.newPassword()));

        userRepository.save(user);
    }
}
