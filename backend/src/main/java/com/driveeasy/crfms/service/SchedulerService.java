package com.driveeasy.crfms.service;

import com.driveeasy.crfms.entity.*;
import com.driveeasy.crfms.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

/** Every minute: refresh derived vehicle statuses and raise pickup / return / late / maintenance notifications. */
@Component @RequiredArgsConstructor
public class SchedulerService {
    private final BookingRepository bookings;
    private final VehicleStatusService statusService;
    private final NotificationService notifications;
    private final MaintenanceService maintenance;
    private final RevokedTokenRepository revoked;

    @Scheduled(initialDelay = 5000, fixedDelay = 60000)
    @Transactional
    public void tick() {
        LocalDateTime now = LocalDateTime.now();
        statusService.refreshAll();
        for (Booking b : bookings.findByStatusAndStartDateBetween(Booking.Status.CONFIRMED, now, now.plusHours(24)))
            notifications.send(b.getCustomer(), "REMINDER", "Pickup reminder: booking #" + b.getId() + " (" + b.getVehicle().label() + ") starts " + b.getStartDate()
                    + " at " + b.getPickupBranch().getName() + ".", "PICKUP:" + b.getId());
        for (Booking b : bookings.findByStatusAndEndDateBetween(Booking.Status.ACTIVE, now, now.plusHours(24)))
            notifications.send(b.getCustomer(), "REMINDER", "Return reminder: " + b.getVehicle().label() + " is due back " + b.getEndDate()
                    + " at " + b.getReturnBranch().getName() + ". Late returns cost Rs 200/hour.", "RETURN:" + b.getId());
        for (Booking b : bookings.findByStatusAndEndDateBefore(Booking.Status.ACTIVE, now)) {
            notifications.send(b.getCustomer(), "LATE", "Booking #" + b.getId() + " is overdue. Please return " + b.getVehicle().label() + " now - late fines apply.", "LATE:" + b.getId());
            notifications.sendToRole(Role.STAFF, "LATE", "Late return: booking #" + b.getId() + " (" + b.getCustomer().getFullName() + ", " + b.getVehicle().getPlateNumber() + ").", "LATE:" + b.getId());
        }
        maintenance.alertAllDue();
        revoked.deleteExpired(now);
    }
}
