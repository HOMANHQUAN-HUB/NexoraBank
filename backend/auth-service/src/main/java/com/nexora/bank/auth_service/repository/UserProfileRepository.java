package com.nexora.bank.auth_service.repository;

import com.nexora.bank.auth_service.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {

    boolean existsByPhone(String phone);
}
