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

/**
 * Vehicle status is never set by users: it is derived from maintenance and booking state.
 * MAINTENANCE (service in progress) > RENTED (active booking) > BOOKED (confirmed future booking) > AVAILABLE.
 */
@Service @RequiredArgsConstructor
public class VehicleStatusService {
    private final VehicleRepository vehicles;
    private final BookingRepository bookings;
    private final MaintenanceRepository maintenance;

    @Transactional
    public void refresh(Vehicle v) {
        Vehicle.Status s;
        if (maintenance.existsByVehicleIdAndStatus(v.getId(), Maintenance.Status.IN_PROGRESS)) s = Vehicle.Status.MAINTENANCE;
        else if (bookings.existsByVehicleIdAndStatus(v.getId(), Booking.Status.ACTIVE)) s = Vehicle.Status.RENTED;
        else if (bookings.existsByVehicleIdAndStatusAndEndDateAfter(v.getId(), Booking.Status.CONFIRMED, LocalDateTime.now())) s = Vehicle.Status.BOOKED;
        else s = Vehicle.Status.AVAILABLE;
        if (v.getStatus() != s) { v.setStatus(s); vehicles.save(v); }
    }

    @Transactional
    public void refreshAll() { vehicles.findByRetiredFalse().forEach(this::refresh); }
}
