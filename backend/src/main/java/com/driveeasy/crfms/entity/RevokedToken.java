package com.driveeasy.crfms.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.*;
import java.time.*;

/** Server-side deny-list entry: an access token (by jti) that was invalidated by logout. */
@Entity @Table(name = "revoked_tokens") @Getter @Setter @NoArgsConstructor
public class RevokedToken {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true) private String jti;
    @Column(nullable = false) private LocalDateTime expiresAt;
    public RevokedToken(String jti, LocalDateTime expiresAt) { this.jti = jti; this.expiresAt = expiresAt; }
}
