package com.nexora.bank.auth_service.projection;

import com.nexora.bank.auth_service.enums.Role;
import com.nexora.bank.auth_service.enums.UserStatus;

public interface UserProjection {
    Long getId();
    String getUsername();
    String getPassword();
    String getEmail();
    Role getRole();
    UserStatus getUserStatus();
}
