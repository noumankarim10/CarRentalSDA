package com.driveeasy.crfms.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.Date;
import java.util.UUID;

/** Creates and verifies short-lived access tokens (HS256). Every token carries a unique jti for the deny-list. */
@Component
public class JwtUtil {
    private final SecretKey key;
    private final long accessTtlMinutes;

    public JwtUtil(@Value("${app.jwt.secret}") String secret,
                   @Value("${app.jwt.access-ttl-minutes:15}") long accessTtlMinutes) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessTtlMinutes = accessTtlMinutes;
    }

    public String createAccessToken(Long userId, String email, String role) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(email).id(UUID.randomUUID().toString())
                .claim("uid", userId).claim("role", role)
                .issuedAt(Date.from(now)).expiration(Date.from(now.plusSeconds(accessTtlMinutes * 60)))
                .signWith(key).compact();
    }

    /** Throws JwtException when the signature is wrong or the token is expired. */
    public Claims parse(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }

    public LocalDateTime expiryOf(Claims c) { return LocalDateTime.ofInstant(c.getExpiration().toInstant(), ZoneId.systemDefault()); }
}
