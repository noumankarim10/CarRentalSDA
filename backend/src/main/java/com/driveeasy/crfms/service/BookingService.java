package com.driveeasy.crfms.service;
import com.driveeasy.crfms.config.BillingProperties;
import com.driveeasy.crfms.dto.*;
import com.driveeasy.crfms.dto.AuthDtos.*;
import com.driveeasy.crfms.dto.BookingDtos.*;
import com.driveeasy.crfms.dto.FleetDtos.*;
import com.driveeasy.crfms.dto.OpsDtos.*;
import com.driveeasy.crfms.entity.*;
import com.driveeasy.crfms.exception.*;
import com.driveeasy.crfms.repository.*;
import com.driveeasy.crfms.security.AppPrincipal;
import com.driveeasy.crfms.service.billing.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.math.*;
import java.time.*;
import java.util.*;

@Service @RequiredArgsConstructor
public class BookingService {
    private final BookingRepository bookings;
    private final VehicleRepository vehicles;
    private final CustomerRepository customers;
    private final BranchRepository branches;
    private final MaintenanceRepository maintenance;
    private final VerificationService verification;
    private final BillingService billing;
    private final VehicleStatusService statusService;
    private final NotificationService notifications;

    /**
     * Creates a booking. The vehicle row is locked (SELECT ... FOR UPDATE) inside this transaction, so two concurrent
     * requests for the same vehicle are serialised and the date-overlap check below can never be raced.
     */
    @Transactional
    public BookingDto create(Long customerId, CreateBookingRequest r) {
        Customer c = customers.findById(customerId).orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        if (!r.endDate().isAfter(r.startDate())) throw new BadRequestException("Return date/time must be after the pickup date/time");
        if (r.startDate().isBefore(LocalDateTime.now().minusMinutes(5))) throw new BadRequestException("Pickup time cannot be in the past");
        if (c.isBlacklisted()) throw new BadRequestException("Your account is blacklisted and cannot make bookings");
        if (!r.withDriver()) verification.assertSelfDriveEligible(c, r.startDate().toLocalDate(), r.endDate().toLocalDate());

        Vehicle v = vehicles.findByIdForUpdate(r.vehicleId()).orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));
        if (v.isRetired()) throw new ResourceNotFoundException("Vehicle not found");
        if (v.getStatus() == Vehicle.Status.MAINTENANCE || maintenance.countBlocking(v.getId(), r.startDate().toLocalDate(), r.endDate().toLocalDate()) > 0)
            throw new BadRequestException("This vehicle is under maintenance for the selected dates and cannot be booked");
        if (bookings.countOverlapping(v.getId(), r.startDate(), r.endDate()) > 0)
            throw new ConflictException("This vehicle is already booked for the selected dates");

        Branch returnBranch = v.getBranch();
        if (r.returnBranchId() != null && !r.returnBranchId().equals(v.getBranch().getId()))
            returnBranch = branches.findById(r.returnBranchId()).filter(Branch::isActive).orElseThrow(() -> new ResourceNotFoundException("Return branch not found"));

        long days = billing.daysBetween(r.startDate(), r.endDate());
        BigDecimal rent = billing.rent(v.getEffectiveRate(), days);

        Booking b = new Booking();
        b.setCustomer(c); b.setVehicle(v); b.setPickupBranch(v.getBranch()); b.setReturnBranch(returnBranch);
        b.setStartDate(r.startDate()); b.setEndDate(r.endDate()); b.setWithDriver(r.withDriver());
        b.setDailyRate(v.getEffectiveRate()); b.setRentAmount(rent); b.setDepositAmount(billing.deposit(rent));
        b.setDepositPaid(true);                                   // simulated payment - no real gateway
        b.setPaymentReference("SIM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        b.setStatus(Booking.Status.CONFIRMED);
        bookings.save(b);

        statusService.refresh(v);
        notifications.send(c, "BOOKING", "Booking #" + b.getId() + " confirmed: " + v.label() + " from " + b.getStartDate().toLocalDate()
                + " to " + b.getEndDate().toLocalDate() + ". Security deposit Rs " + b.getDepositAmount().toPlainString() + " received (ref " + b.getPaymentReference() + ").");
        if (r.withDriver()) notifications.sendToRole(Role.STAFF, "BOOKING", "Booking #" + b.getId() + " needs a driver assigned.", "DRIVER-NEEDED:" + b.getId());
        return BookingDto.from(b);
    }

    @Transactional
    public BookingDto cancel(Long bookingId, AppPrincipal who) {
        Booking b = find(bookingId);
        assertCanAccess(b, who);
        if (b.getStatus() != Booking.Status.CONFIRMED) throw new BadRequestException("Only confirmed bookings that have not been picked up can be cancelled");
        b.setStatus(Booking.Status.CANCELLED);
        bookings.save(b);
        statusService.refresh(b.getVehicle());
        notifications.send(b.getCustomer(), "BOOKING", "Booking #" + b.getId() + " was cancelled. Your deposit of Rs " + b.getDepositAmount().toPlainString() + " will be refunded.");
        if (b.getDriver() != null) notifications.send(b.getDriver(), "TRIP", "Trip for booking #" + b.getId() + " was cancelled.");
        return BookingDto.from(b);
    }

    @Transactional
    public BookingDto acceptAgreement(Long bookingId, AppPrincipal who) {
        Booking b = find(bookingId);
        if (!b.getCustomer().getId().equals(who.getId())) throw new ResourceNotFoundException("Booking not found");
        if (b.getStatus() != Booking.Status.CONFIRMED) throw new BadRequestException("The agreement can only be accepted for a confirmed booking");
        if (!b.isAgreementAccepted()) {
            b.setAgreementAccepted(true); b.setAgreementAcceptedAt(LocalDateTime.now()); b.setAgreementAcceptedBy(who.getId());
            bookings.save(b);
        }
        return BookingDto.from(b);
    }

    @Transactional(readOnly = true)
    public List<BookingDto> all(String status) {
        List<Booking> list = status == null || status.isBlank() ? bookings.findAllByOrderByCreatedAtDesc()
                : bookings.findByStatusOrderByStartDateAsc(Booking.Status.valueOf(status.toUpperCase()));
        return list.stream().map(BookingDto::from).toList();
    }

    @Transactional(readOnly = true)
    public List<BookingDto> mine(Long customerId) { return bookings.findByCustomerIdOrderByCreatedAtDesc(customerId).stream().map(BookingDto::from).toList(); }

    @Transactional(readOnly = true)
    public InvoiceDto invoice(Long bookingId, AppPrincipal who) {
        Booking b = find(bookingId);
        assertCanAccess(b, who);
        return billing.invoice(b);
    }

    public Booking find(Long id) { return bookings.findById(id).orElseThrow(() -> new ResourceNotFoundException("Booking not found")); }

    /** Customers may only touch their own bookings; staff/admin/fleet manager may act on any. */
    public void assertCanAccess(Booking b, AppPrincipal who) {
        if (who.getRole() == Role.CUSTOMER && !b.getCustomer().getId().equals(who.getId())) throw new ResourceNotFoundException("Booking not found");
        if (who.getRole() == Role.DRIVER) throw new ResourceNotFoundException("Booking not found");
    }
}
