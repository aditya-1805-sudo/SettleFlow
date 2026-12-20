package org.example.authservice.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="refresh_tokens")
@Getter
@Setter
public class RefreshToken {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name="id", nullable = false,unique = true)
    private UUID Id;
    @Column(name="user_id",nullable = false)
    private UUID userId;
    @Column(name="token_hash",nullable = false,unique = true,length = 64)
    private String tokenHash;
    @Column(name="family_id",nullable = false)
    private UUID familyId;
    @Column(name="replaced_by")
    private UUID replacedBy;
    @Column(name="expires_at",nullable = false)
    private Instant expiresAt;
    @Column(name="revoked_at")
    private Instant revokedAt;
    @Column(name="created_at",nullable = false,updatable = false)
    private Instant createdAt;
    public RefreshToken(UUID userId,String tokenHash,UUID familyId,Instant expiresAt){
        this.userId=userId;
        this.tokenHash=tokenHash;
        this.familyId=familyId;
        this.expiresAt=expiresAt;
        this.createdAt=Instant.now();
    }

    public RefreshToken() {

    }
    public void markReplacedBy(UUID newTokenId, Instant now) {
        this.replacedBy = newTokenId;
        this.revokedAt = now;
    }
}
