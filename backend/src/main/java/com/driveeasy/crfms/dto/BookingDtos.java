package com.driveeasy.crfms.dto;
import com.driveeasy.crfms.entity.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

public final class BookingDtos {
    private BookingDtos() { }

    public record CreateBookingRequest(@NotNull Long vehicleId, @NotNull LocalDateTime startDate, @NotNull LocalDateTime endDate,
                                       boolean withDriver, Long returnBranchId, String paymentMethod) { }
    public record AssignDriverRequest(@NotNull Long bookingId, @NotNull Long driverId) { }
    public record AvailabilityRequest(boolean available) { }

    public record BookingDto(Long id, Long customerId, String customerName, Long vehicleId, String vehicleLabel, String plateNumber,
                             Long pickupBranchId, String pickupBranchName, Long returnBranchId, String returnBranchName,
                             LocalDateTime startDate, LocalDateTime endDate, boolean withDriver, Long driverId, String driverName,
                             String status, BigDecimal dailyRate, BigDecimal rentAmount, BigDecimal depositAmount, boolean depositPaid,
                             String paymentReference, boolean agreementAccepted, LocalDateTime agreementAcceptedAt,
                             LocalDateTime pickedUpAt, LocalDateTime returnedAt, BigDecimal totalBilled, BigDecimal balanceDue,
                             boolean late) {
        public static BookingDto from(Booking b) {
            Driver d = b.getDriver();
            boolean late = b.getStatus() == Booking.Status.ACTIVE && b.getEndDate().isBefore(LocalDateTime.now());
            return new BookingDto(b.getId(), b.getCustomer().getId(), b.getCustomer().getFullName(), b.getVehicle().getId(),
                    b.getVehicle().label(), b.getVehicle().getPlateNumber(), b.getPickupBranch().getId(), b.getPickupBranch().getName(),
                    b.getReturnBranch().getId(), b.getReturnBranch().getName(), b.getStartDate(), b.getEndDate(), b.isWithDriver(),
                    d != null ? d.getId() : null, d != null ? d.getFullName() : null, b.getStatus().name(), b.getDailyRate(),
                    b.getRentAmount(), b.getDepositAmount(), b.isDepositPaid(), b.getPaymentReference(), b.isAgreementAccepted(),
                    b.getAgreementAcceptedAt(), b.getPickedUpAt(), b.getReturnedAt(), b.getTotalBilled(), b.getBalanceDue(), late);
        }
    }

    public record InvoiceLine(String label, String description, BigDecimal quantity, BigDecimal unitPrice, BigDecimal amount) { }
    public record InvoiceDto(Long bookingId, String invoiceNumber, LocalDateTime issuedAt, String customerName, String customerEmail,
                             String vehicle, String plateNumber, String pickupBranch, String returnBranch,
                             LocalDateTime startDate, LocalDateTime endDate, LocalDateTime returnedAt, List<InvoiceLine> lines,
                             BigDecimal total, BigDecimal depositPaid, boolean refund, BigDecimal refundDue, BigDecimal balanceDue,
                             String settlementLabel) { }
}
