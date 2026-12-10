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

/** Live availability of a vehicle for a date window (bookings + maintenance). */
@Service @RequiredArgsConstructor
public class AvailabilityService {
    private final BookingRepository bookings;
    private final MaintenanceRepository maintenance;

    @Transactional(readOnly = true)
    public boolean isAvailable(Vehicle v, LocalDateTime start, LocalDateTime end) {
        if (v.isRetired()) return false;
        if (start == null || end == null) return v.getStatus() != Vehicle.Status.MAINTENANCE;
        if (maintenance.countBlocking(v.getId(), start.toLocalDate(), end.toLocalDate()) > 0) return false;
        return bookings.countOverlapping(v.getId(), start, end) == 0;
    }
}
