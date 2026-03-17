package com.lms.loan_management_system.loan_management_system_auth.loan_management_system_auth_repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.lms.loan_management_system.loan_management_system_auth.loan_management_system_auth_enity.RefreshToken;
import com.lms.loan_management_system.loan_management_system_auth.loan_management_system_auth_enity.User;

import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByToken(String token);

    @Modifying
    @Query("UPDATE RefreshToken rt SET rt.revoked = true WHERE rt.user = :user")
    void revokeAllUserTokens(@Param("user") User user);

    @Modifying
    @Query("DELETE FROM RefreshToken rt WHERE rt.user = :user AND (rt.revoked = true OR rt.expiryDate < CURRENT_TIMESTAMP)")
    void deleteExpiredAndRevokedTokensByUser(@Param("user") User user);
}
