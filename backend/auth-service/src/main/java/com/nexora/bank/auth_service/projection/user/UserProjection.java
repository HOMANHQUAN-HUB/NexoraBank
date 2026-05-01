package com.nexora.bank.auth_service.projection.user;

import com.nexora.bank.auth_service.enums.user.Role;
import com.nexora.bank.auth_service.enums.user.UserStatus;

import java.time.LocalDateTime;

public interface UserProjection {
    Long getId();
    String getUsername();
    String getPassword();
    String getEmail();
    Role getRole();
    UserStatus getUserStatus();
    LocalDateTime getLastLogin();
}
