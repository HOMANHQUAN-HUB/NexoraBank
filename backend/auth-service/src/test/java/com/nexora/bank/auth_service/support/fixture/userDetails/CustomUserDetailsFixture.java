package com.nexora.bank.auth_service.support.fixture.userDetails;

import com.nexora.bank.auth_service.security.userDetails.CustomUserDetails;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class CustomUserDetailsFixture {

    public static CustomUserDetails buildUserDetails() {
        return CustomUserDetails.builder()
                .id(1L)
                .username("user123")
                .password("encoded-password")
                .build();
    }
}