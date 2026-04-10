package com.nexora.bank.auth_service.service.helper.auth.register;

import com.nexora.bank.auth_service.dto.auth.register.request.UserRegisterRequestDto;
import com.nexora.bank.auth_service.entity.User;
import com.nexora.bank.auth_service.entity.UserProfile;
import com.nexora.bank.auth_service.enums.Role;
import com.nexora.bank.auth_service.enums.UserStatus;
import com.nexora.bank.auth_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class CreateCompleteUserHelper {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    private UserProfile buildUserProfile(UserRegisterRequestDto request) {
        return UserProfile.of(
                request.fullName(),
                request.dateOfBirth(),
                request.phone(),
                request.address(),
                request.gender()
        );
    }

    public void createUserWithCustomerRole(UserRegisterRequestDto request) {
        UserProfile userProfile = buildUserProfile(request);

        User user = User.of(
                request.username(),
                passwordEncoder.encode(request.password()),
                request.email(),
                UserStatus.ACTIVE,
                Role.CUSTOMER
        );
        user.setUserProfile(userProfile);

        userRepository.save(user);

        log.info("User with ID: {} & role CUSTOMER saved successfully.", user.getId());
    }

    public void createUserWithStaffRole(UserRegisterRequestDto request) {
        UserProfile userProfile = buildUserProfile(request);

        User user = User.of(
                request.username(),
                passwordEncoder.encode(request.password()),
                request.email(),
                UserStatus.ACTIVE,
                Role.STAFF
        );
        user.setUserProfile(userProfile);

        userRepository.save(user);

        log.info("User with ID: {} & role STAFF saved successfully.", user.getId());
    }
}
