package org.example.authservice.repository;

import jakarta.persistence.LockModeType;
import org.example.authservice.models.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("Select rt from RefreshToken rt where rt.tokenHash= :tokenHash")
    Optional<RefreshToken> findTokenHashForUpdate(@Param("tokenHash")String tokenHash);

    @Modifying
    @Query("Update RefreshToken rt set rt.revokedAt=:now where rt.familyId=:familyId and rt.revokedAt is NULL")
    int revokeFamily(@Param("familyId") UUID familyId, @Param("now")Instant now);
}
