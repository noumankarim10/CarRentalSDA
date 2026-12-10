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
public class InspectionService {
    private final BookingRepository bookings;
    private final InspectionRepository inspections;
    private final BranchRepository branches;
    private final VehicleRepository vehicles;
    private final FileStorageService files;
    private final VerificationService verification;
    private final BillingService billing;
    private final VehicleStatusService statusService;
    private final NotificationService notifications;
    private final MaintenanceService maintenance;

    /** Pickup: condition photos, fuel level (%) and odometer (km); requires the signed digital agreement. */
    @Transactional
    public InspectionDto pickup(AppPrincipal staff, Long bookingId, int fuel, int odometer, boolean damage, String notes, List<MultipartFile> photos) {
        Booking b = bookings.findById(bookingId).orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        if (b.getStatus() != Booking.Status.CONFIRMED) throw new BadRequestException("Only confirmed bookings can be picked up");
        if (!b.isAgreementAccepted()) throw new BadRequestException("The customer must accept the digital rental agreement before pickup");
        if (b.isWithDriver() && b.getDriver() == null) throw new BadRequestException("Assign a driver before pickup");
        if (!b.isWithDriver()) verification.assertSelfDriveEligible(b.getCustomer(), LocalDate.now(), b.getEndDate().toLocalDate());
        else if (b.getCustomer().isBlacklisted()) throw new BadRequestException("This customer is blacklisted");
        checkFuel(fuel);
        Vehicle v = b.getVehicle();
        if (odometer < v.getOdometerKm()) throw new BadRequestException("Odometer cannot be lower than the vehicle's last reading (" + v.getOdometerKm() + " km)");

        Inspection i = build(b, Inspection.Type.PICKUP, fuel, odometer, damage, notes, photos, staff);
        b.setStatus(Booking.Status.ACTIVE); b.setPickedUpAt(LocalDateTime.now());
        bookings.save(b);
        v.setOdometerKm(odometer);
        vehicles.save(v);
        statusService.refresh(v);
        notifications.send(b.getCustomer(), "PICKUP", "Pickup recorded for booking #" + b.getId() + ". Return due " + b.getEndDate() + " at " + b.getReturnBranch().getName() + ".");
        return InspectionDto.from(i);
    }

    /** Return: inspection -> automatic bill (rent, driver, late, fuel, mileage, damage, branch fee) -> deposit deducted -> invoice. */
    @Transactional
    public InvoiceDto returnVehicle(AppPrincipal staff, Long bookingId, int fuel, int odometer, boolean newDamage, String notes,
                                    List<MultipartFile> photos, LocalDateTime returnedAt, Long returnBranchId) {
        Booking b = bookings.findById(bookingId).orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        if (b.getStatus() != Booking.Status.ACTIVE) throw new BadRequestException("Only rentals that have been picked up can be returned");
        checkFuel(fuel);
        Inspection pickup = inspections.findFirstByBookingIdAndTypeOrderByIdDesc(bookingId, Inspection.Type.PICKUP)
                .orElseThrow(() -> new BadRequestException("No pickup inspection recorded for this booking"));
        if (odometer < pickup.getOdometerKm()) throw new BadRequestException("Return odometer cannot be lower than the pickup odometer (" + pickup.getOdometerKm() + " km)");
        LocalDateTime when = returnedAt != null ? returnedAt : LocalDateTime.now();
        if (when.isBefore(b.getPickedUpAt())) throw new BadRequestException("Return time cannot be before the pickup time");
        Branch actual = b.getReturnBranch();
        if (returnBranchId != null) actual = branches.findById(returnBranchId).filter(Branch::isActive).orElseThrow(() -> new ResourceNotFoundException("Return branch not found"));

        Inspection ret = build(b, Inspection.Type.RETURN, fuel, odometer, newDamage, notes, photos, staff);
        b.setReturnBranch(actual); b.setReturnedAt(when);
        billing.finalizeBill(b, pickup, ret, when, actual);
        b.setStatus(Booking.Status.COMPLETED);
        bookings.save(b);

        Vehicle v = b.getVehicle();
        v.setOdometerKm(odometer); v.setBranch(actual);
        vehicles.save(v);
        statusService.refresh(v);
        maintenance.alertForVehicle(v.getId());

        InvoiceDto invoice = billing.invoice(b);
        notifications.send(b.getCustomer(), "RETURN", "Return completed for booking #" + b.getId() + ". Total Rs " + invoice.total().toPlainString() + " - "
                + invoice.settlementLabel() + ": Rs " + (invoice.refund() ? invoice.refundDue() : invoice.balanceDue()).toPlainString() + ". Your invoice is ready.");
        return invoice;
    }

    @Transactional(readOnly = true)
    public List<InspectionDto> forBooking(Long bookingId) { return inspections.findByBookingIdOrderByIdAsc(bookingId).stream().map(InspectionDto::from).toList(); }

    private void checkFuel(int fuel) { if (fuel < 0 || fuel > 100) throw new BadRequestException("Fuel level must be between 0 and 100 %"); }

    private Inspection build(Booking b, Inspection.Type type, int fuel, int odo, boolean damage, String notes, List<MultipartFile> photos, AppPrincipal staff) {
        Inspection i = new Inspection();
        i.setBooking(b); i.setType(type); i.setFuelPercent(fuel); i.setOdometerKm(odo); i.setNewDamage(damage); i.setNotes(notes);
        i.setInspectedBy(staff.getFullName());
        if (photos != null) {
            List<String> paths = new ArrayList<>();
            for (MultipartFile f : photos) if (f != null && !f.isEmpty()) paths.add(files.store(f, "inspections"));
            if (!paths.isEmpty()) i.setPhotoPaths(String.join(",", paths));
        }
        return inspections.save(i);
    }
}
