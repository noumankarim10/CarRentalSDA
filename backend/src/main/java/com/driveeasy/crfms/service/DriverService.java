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
public class DriverService {
    private final DriverRepository drivers;
    private final BookingRepository bookings;
    private final NotificationService notifications;

    /** Drivers who are switched on and (when a window is given) free of other trips in that window. */
    @Transactional(readOnly = true)
    public List<UserDto> available(LocalDateTime start, LocalDateTime end) {
        List<UserDto> out = new ArrayList<>();
        for (Driver d : drivers.findByAvailableTrueAndActiveTrue()) {
            if (start != null && end != null && bookings.countDriverOverlap(d.getId(), List.of(Booking.Status.CONFIRMED, Booking.Status.ACTIVE), start, end) > 0) continue;
            out.add(UserDto.from(d, false));
        }
        return out;
    }

    @Transactional
    public BookingDto assign(AssignDriverRequest r) {
        Booking b = bookings.findById(r.bookingId()).orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        Driver d = drivers.findById(r.driverId()).orElseThrow(() -> new ResourceNotFoundException("Driver not found"));
        if (!b.isWithDriver()) throw new BadRequestException("This booking is self-drive; it does not need a driver");
        if (b.getStatus() != Booking.Status.CONFIRMED) throw new BadRequestException("A driver can only be assigned to a confirmed booking before pickup");
        if (!d.isActive() || !d.isAvailable()) throw new BadRequestException("Driver is not available");
        boolean same = b.getDriver() != null && b.getDriver().getId().equals(d.getId());
        if (!same && bookings.countDriverOverlap(d.getId(), List.of(Booking.Status.CONFIRMED, Booking.Status.ACTIVE), b.getStartDate(), b.getEndDate()) > 0)
            throw new ConflictException("Driver already has a trip in this period");
        b.setDriver(d);
        bookings.save(b);
        notifications.send(d, "TRIP", "You were assigned booking #" + b.getId() + ": " + b.getVehicle().label() + ", " + b.getStartDate() + " from " + b.getPickupBranch().getName() + ".");
        notifications.send(b.getCustomer(), "BOOKING", "Driver " + d.getFullName() + " was assigned to booking #" + b.getId() + ".");
        return BookingDto.from(b);
    }

    @Transactional(readOnly = true)
    public List<BookingDto> trips(Long driverId) { return bookings.findByDriverIdOrderByStartDateDesc(driverId).stream().map(BookingDto::from).toList(); }

    @Transactional
    public UserDto setAvailability(Long driverId, boolean available) {
        Driver d = drivers.findById(driverId).orElseThrow(() -> new ResourceNotFoundException("Driver not found"));
        d.setAvailable(available);
        return UserDto.from(drivers.save(d), false);
    }
}
