package com.driveeasy.crfms.dto;
import com.driveeasy.crfms.entity.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

public final class OpsDtos {
    private OpsDtos() { }

    public static String fileUrl(String path) { return path == null || path.isBlank() ? null : "/api/files/" + path; }

    // --- verification
    public record DocumentDto(Long id, Long customerId, String customerName, String type, String status, String fileUrl,
                              String originalName, String reviewNote, String reviewedBy, LocalDateTime uploadedAt) {
        public static DocumentDto from(Document d) {
            return new DocumentDto(d.getId(), d.getCustomer().getId(), d.getCustomer().getFullName(), d.getType().name(),
                    d.getStatus().name(), OpsDtos.fileUrl(d.getFilePath()), d.getOriginalName(), d.getReviewNote(), d.getReviewedBy(), d.getUploadedAt());
        }
    }
    public record ReviewRequest(String note) { }
    public record BlacklistRequest(@NotNull Long customerId, boolean blacklisted, String reason) { }
    public record CustomerVerificationDto(Long id, String fullName, String email, LocalDate dateOfBirth, int age, String licenseNumber,
                                          LocalDate licenseExpiry, boolean licenseExpired, boolean blacklisted, String blacklistReason,
                                          String cnicStatus, String licenseStatus, boolean verified) { }

    // --- inspections
    public record InspectionDto(Long id, Long bookingId, String type, int fuelPercent, int odometerKm, boolean newDamage, String notes,
                                List<String> photos, String inspectedBy, LocalDateTime createdAt) {
        public static InspectionDto from(Inspection i) {
            List<String> photos = i.getPhotoPaths() == null || i.getPhotoPaths().isBlank() ? List.of()
                    : Arrays.stream(i.getPhotoPaths().split(",")).map(OpsDtos::fileUrl).toList();
            return new InspectionDto(i.getId(), i.getBooking().getId(), i.getType().name(), i.getFuelPercent(), i.getOdometerKm(),
                    i.isNewDamage(), i.getNotes(), photos, i.getInspectedBy(), i.getCreatedAt());
        }
    }

    // --- maintenance
    public record MaintenanceRequest(@NotNull Long vehicleId, @NotBlank String description, LocalDate dueDate, @Min(0) Integer dueKm) { }
    public record MaintenanceCompleteRequest(@DecimalMin("0.0") BigDecimal cost, String notes) { }
    public record MaintenanceDto(Long id, Long vehicleId, String vehicleLabel, String plateNumber, int vehicleOdometerKm, String description,
                                 LocalDate dueDate, Integer dueKm, String status, BigDecimal cost, String notes, Integer odometerAtService,
                                 LocalDateTime completedAt, boolean due, LocalDateTime createdAt) { }

    // --- notifications
    public record NotificationDto(Long id, String type, String message, boolean read, LocalDateTime createdAt) {
        public static NotificationDto from(Notification n) { return new NotificationDto(n.getId(), n.getType(), n.getMessage(), n.isRead(), n.getCreatedAt()); }
    }

    // --- feedback & complaints
    public record FeedbackRequest(@NotNull Long bookingId, @Min(1) @Max(5) int rating, @Size(max = 1000) String comment) { }
    public record FeedbackDto(Long id, Long bookingId, String customerName, int rating, String comment, LocalDateTime createdAt) {
        public static FeedbackDto from(Feedback f) { return new FeedbackDto(f.getId(), f.getBooking().getId(), f.getCustomer().getFullName(), f.getRating(), f.getComment(), f.getCreatedAt()); }
    }
    public record ComplaintRequest(Long bookingId, @NotBlank String subject, @NotBlank String description) { }
    public record ResolveRequest(@NotBlank String resolution) { }
    public record ComplaintDto(Long id, Long customerId, String customerName, Long bookingId, String subject, String description, String status,
                               String resolution, String resolvedBy, LocalDateTime createdAt, LocalDateTime resolvedAt) {
        public static ComplaintDto from(Complaint c) {
            return new ComplaintDto(c.getId(), c.getCustomer().getId(), c.getCustomer().getFullName(), c.getBooking() != null ? c.getBooking().getId() : null,
                    c.getSubject(), c.getDescription(), c.getStatus().name(), c.getResolution(), c.getResolvedBy(), c.getCreatedAt(), c.getResolvedAt());
        }
    }
}
