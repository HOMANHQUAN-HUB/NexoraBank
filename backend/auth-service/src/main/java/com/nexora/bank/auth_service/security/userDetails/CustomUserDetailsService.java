package com.nexora.bank.auth_service.security.userDetails;

import com.nexora.bank.auth_service.projection.user.UserProjection;
import com.nexora.bank.auth_service.repository.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserProjection userProjection = userRepository.findProjectionByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        return CustomUserDetails.builder()
                .id(userProjection.getId())
                .username(userProjection.getUsername())
                .password(userProjection.getPassword())
                .userStatus(userProjection.getUserStatus())
                .role(userProjection.getRole())
                .build();
    }
}