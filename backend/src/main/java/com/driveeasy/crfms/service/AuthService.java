package com.driveeasy.crfms.service;
import com.driveeasy.crfms.dto.*;
import com.driveeasy.crfms.dto.AuthDtos.*;
import com.driveeasy.crfms.dto.BookingDtos.*;
import com.driveeasy.crfms.dto.FleetDtos.*;
import com.driveeasy.crfms.dto.OpsDtos.*;
import com.driveeasy.crfms.entity.*;
import com.driveeasy.crfms.exception.*;
import com.driveeasy.crfms.repository.*;
import com.driveeasy.crfms.security.AppPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.math.*;
import java.time.*;
import java.util.*;

import com.driveeasy.crfms.security.JwtUtil;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service @RequiredArgsConstructor
public class AuthService {
    private final UserRepository users;
    private final CustomerRepository customers;
    private final PasswordEncoder encoder;
    private final JwtUtil jwt;
    private final RefreshTokenRepository refreshTokens;
    private final RevokedTokenRepository revoked;
    private final VerificationService verification;
    @Value("${app.jwt.refresh-ttl-days:7}") private long refreshDays;

    @Transactional
    public AuthResponse register(RegisterRequest r) {
        String email = r.email().trim().toLowerCase();
        if (users.existsByEmail(email)) throw new ConflictException("An account with this email already exists");
        Customer c = new Customer();
        c.setFullName(r.fullName().trim()); c.setEmail(email); c.setPasswordHash(encoder.encode(r.password()));
        c.setPhone(r.phone()); c.setDateOfBirth(r.dateOfBirth());
        c.setLicenseNumber(r.licenseNumber()); c.setLicenseExpiry(r.licenseExpiry());
        customers.save(c);
        return issue(c);
    }

    @Transactional
    public AuthResponse login(LoginRequest r) {
        User u = users.findByEmail(r.email().trim().toLowerCase()).orElseThrow(() -> new BadCredentialsException("Invalid email or password"));
        if (!encoder.matches(r.password(), u.getPasswordHash())) throw new BadCredentialsException("Invalid email or password");
        if (!u.isActive()) throw new BadCredentialsException("This account has been deactivated");
        return issue(u);
    }

    /** Refresh-token rotation: the presented token is revoked and a fresh pair is issued. */
    @Transactional
    public AuthResponse refresh(String token) {
        RefreshToken rt = refreshTokens.findByToken(token).orElseThrow(() -> new BadCredentialsException("Invalid refresh token"));
        if (rt.isRevoked() || rt.getExpiresAt().isBefore(LocalDateTime.now())) throw new BadCredentialsException("Refresh token expired or revoked");
        if (!rt.getUser().isActive()) throw new BadCredentialsException("This account has been deactivated");
        rt.setRevoked(true);
        refreshTokens.save(rt);
        return issue(rt.getUser());
    }

    /** Logout is enforced server-side: the access token's jti goes on the deny-list and refresh tokens are revoked. */
    @Transactional
    public void logout(Long userId, String bearerHeader) {
        if (bearerHeader != null && bearerHeader.startsWith("Bearer ")) {
            try {
                Claims c = jwt.parse(bearerHeader.substring(7));
                if (!revoked.existsByJti(c.getId())) revoked.save(new RevokedToken(c.getId(), jwt.expiryOf(c)));
            } catch (Exception ignored) { /* already invalid */ }
        }
        refreshTokens.revokeAllForUser(userId);
    }

    @Transactional(readOnly = true)
    public UserDto me(Long id) {
        User u = users.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return UserDto.from(u, u instanceof Customer && verification.isVerified(id));
    }

    private AuthResponse issue(User u) {
        RefreshToken rt = new RefreshToken();
        rt.setToken(UUID.randomUUID().toString()); rt.setUser(u); rt.setExpiresAt(LocalDateTime.now().plusDays(refreshDays));
        refreshTokens.save(rt);
        String access = jwt.createAccessToken(u.getId(), u.getEmail(), u.getRole().name());
        return new AuthResponse(access, rt.getToken(), UserDto.from(u, u instanceof Customer && verification.isVerified(u.getId())));
    }
}
