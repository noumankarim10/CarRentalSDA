package com.driveeasy.crfms.dto;
import com.driveeasy.crfms.entity.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

public final class AuthDtos {
    private AuthDtos() { }

    public record RegisterRequest(@NotBlank String fullName, @NotBlank @Email String email,
                                  @NotBlank @Size(min = 6, message = "must be at least 6 characters") String password,
                                  String phone, @NotNull @Past LocalDate dateOfBirth,
                                  String licenseNumber, LocalDate licenseExpiry) { }
    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) { }
    public record RefreshRequest(@NotBlank String refreshToken) { }
    public record LogoutRequest(String refreshToken) { }
    public record CreateUserRequest(@NotBlank String fullName, @NotBlank @Email String email,
                                    @NotBlank @Size(min = 6) String password, @NotNull Role role,
                                    String phone, Long branchId, LocalDate dateOfBirth, String driverLicenseNo) { }
    public record UpdateUserRequest(String fullName, String phone, Boolean active, Long branchId) { }

    public record UserDto(Long id, String fullName, String email, String role, String phone, LocalDate dateOfBirth,
                          String licenseNumber, LocalDate licenseExpiry, Boolean blacklisted, Boolean verified,
                          Long branchId, Boolean available, boolean active) {
        public static UserDto from(User u, boolean verified) {
            Customer c = u instanceof Customer cc ? cc : null;
            Long branchId = u instanceof BranchStaff s && s.getBranch() != null ? s.getBranch().getId() : null;
            Boolean available = u instanceof Driver d ? Boolean.valueOf(d.isAvailable()) : null;
            return new UserDto(u.getId(), u.getFullName(), u.getEmail(), u.getRole().name(), u.getPhone(), u.getDateOfBirth(),
                    c != null ? c.getLicenseNumber() : null, c != null ? c.getLicenseExpiry() : null,
                    c != null ? Boolean.valueOf(c.isBlacklisted()) : null, c != null ? Boolean.valueOf(verified) : null,
                    branchId, available, u.isActive());
        }
    }
    public record AuthResponse(String accessToken, String refreshToken, UserDto user) { }
}
