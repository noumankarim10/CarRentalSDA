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
public class MaintenanceService {
    private static final int KM_WARNING = 500;      // alert when within 500 km of the service odometer
    private static final int DAYS_WARNING = 7;      // ... or within 7 days of the service date

    private final MaintenanceRepository repo;
    private final VehicleRepository vehicles;
    private final BookingRepository bookings;
    private final VehicleStatusService statusService;
    private final NotificationService notifications;

    public boolean isDue(Maintenance m) {
        if (m.getStatus() == Maintenance.Status.COMPLETED) return false;
        boolean byDate = m.getDueDate() != null && !m.getDueDate().isAfter(LocalDate.now().plusDays(DAYS_WARNING));
        boolean byKm = m.getDueKm() != null && m.getVehicle().getOdometerKm() >= m.getDueKm() - KM_WARNING;
        return byDate || byKm;
    }

    private MaintenanceDto dto(Maintenance m) {
        Vehicle v = m.getVehicle();
        return new MaintenanceDto(m.getId(), v.getId(), v.label(), v.getPlateNumber(), v.getOdometerKm(), m.getDescription(), m.getDueDate(), m.getDueKm(),
                m.getStatus().name(), m.getCost(), m.getNotes(), m.getOdometerAtService(), m.getCompletedAt(), isDue(m), m.getCreatedAt());
    }

    /** Full history, optionally per vehicle, optionally only items that are due / overdue. */
    @Transactional(readOnly = true)
    public List<MaintenanceDto> list(Long vehicleId, boolean dueOnly) {
        List<Maintenance> list = vehicleId != null ? repo.findByVehicleIdOrderByCreatedAtDesc(vehicleId) : repo.findAllByOrderByCreatedAtDesc();
        return list.stream().filter(m -> !dueOnly || isDue(m)).map(this::dto).toList();
    }

    @Transactional
    public MaintenanceDto schedule(MaintenanceRequest r) {
        if (r.dueDate() == null && r.dueKm() == null) throw new BadRequestException("Schedule the service by date, by kilometres, or both");
        Vehicle v = vehicles.findById(r.vehicleId()).orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));
        Maintenance m = new Maintenance();
        m.setVehicle(v); m.setDescription(r.description()); m.setDueDate(r.dueDate()); m.setDueKm(r.dueKm());
        repo.save(m);
        alertIfDue(m);
        return dto(m);
    }

    /** Takes the vehicle into the workshop: its status becomes MAINTENANCE automatically and it cannot be booked. */
    @Transactional
    public MaintenanceDto start(Long id) {
        Maintenance m = find(id);
        if (m.getStatus() != Maintenance.Status.SCHEDULED) throw new BadRequestException("Only scheduled maintenance can be started");
        if (bookings.existsByVehicleIdAndStatus(m.getVehicle().getId(), Booking.Status.ACTIVE)) throw new BadRequestException("Vehicle is currently rented out");
        m.setStatus(Maintenance.Status.IN_PROGRESS);
        repo.save(m);
        statusService.refresh(m.getVehicle());
        return dto(m);
    }

    @Transactional
    public MaintenanceDto complete(Long id, MaintenanceCompleteRequest r) {
        Maintenance m = find(id);
        if (m.getStatus() == Maintenance.Status.COMPLETED) throw new BadRequestException("Maintenance already completed");
        Vehicle v = m.getVehicle();
        m.setStatus(Maintenance.Status.COMPLETED); m.setCompletedAt(LocalDateTime.now());
        m.setOdometerAtService(v.getOdometerKm());
        if (r != null) { m.setCost(r.cost()); m.setNotes(r.notes()); }
        repo.save(m);
        if (v.getServiceIntervalKm() != null) {          // schedule the next km-based service automatically
            Maintenance next = new Maintenance();
            next.setVehicle(v); next.setDescription("Periodic service (" + v.getServiceIntervalKm() + " km)");
            next.setDueKm(v.getOdometerKm() + v.getServiceIntervalKm());
            repo.save(next);
        }
        statusService.refresh(v);
        return dto(m);
    }

    /** Fleet-manager alert for one record; refKey keeps it from repeating. */
    @Transactional
    public void alertIfDue(Maintenance m) {
        if (isDue(m)) notifications.sendToRole(Role.FLEET_MANAGER, "MAINTENANCE", "Service due: " + m.getVehicle().label() + " (" + m.getVehicle().getPlateNumber()
                + ") - " + m.getDescription(), "MAINT:" + m.getId() + ":" + m.getVehicle().getOdometerKm() / 100);
    }

    @Transactional
    public void alertAllDue() { repo.findByStatusNot(Maintenance.Status.COMPLETED).forEach(this::alertIfDue); }

    @Transactional
    public void alertForVehicle(Long vehicleId) {
        repo.findByVehicleIdOrderByCreatedAtDesc(vehicleId).stream().filter(m -> m.getStatus() != Maintenance.Status.COMPLETED).forEach(this::alertIfDue);
    }

    private Maintenance find(Long id) { return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Maintenance record not found")); }
}
