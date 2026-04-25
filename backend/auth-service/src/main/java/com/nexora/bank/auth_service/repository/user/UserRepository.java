package com.nexora.bank.auth_service.repository.user;

import com.nexora.bank.auth_service.entity.user.User;
import com.nexora.bank.auth_service.projection.user.UserProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    @Modifying
    @Query("UPDATE User u SET u.lastLogin = :lastLogin WHERE u.id = :id")
    void updateLastLoginAt(@Param("id") Long id, @Param("lastLogin") LocalDateTime lastLogin);

    boolean existsByEmail(String email);
    boolean existsByUsername(String username);

    Optional<User> findByEmail(String email);
    Optional<UserProjection> findProjectionById(@Param("id") Long id);
    Optional<UserProjection> findProjectionByUsername(String username);
}
