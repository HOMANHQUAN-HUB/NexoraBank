package com.nexora.bank.customer_service.repository.userProfile;

import com.nexora.bank.customer_service.entity.userProfile.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {

    boolean existsByPhone(String phone);
}
