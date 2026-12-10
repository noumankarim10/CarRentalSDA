package com.driveeasy.crfms.service;
import com.driveeasy.crfms.dto.*;
import com.driveeasy.crfms.dto.BookingDtos.*;
import com.driveeasy.crfms.dto.OpsDtos.*;
import com.driveeasy.crfms.entity.*;
import com.driveeasy.crfms.exception.*;
import com.driveeasy.crfms.repository.*;
import com.driveeasy.crfms.security.AppPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.*;
import java.time.*;
import java.util.*;

/** Role-aware dashboard numbers. */
@Service @RequiredArgsConstructor
public class DashboardService {
    private final BookingRepository bookings;
    private final VehicleRepository vehicles;
    private final MaintenanceRepository maintenanceRepo;
    private final MaintenanceService maintenance;
    private final ComplaintRepository complaints;
    private final DocumentRepository docs;
    private final DriverRepository drivers;
    private final CustomerRepository customers;
    private final VerificationService verification;
    private final FeedbackRepository feedback;

    @Transactional(readOnly = true)
    public Map<String, Object> build(AppPrincipal p) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("role", p.getRole().name());
        switch (p.getRole()) {
            case ADMIN, FLEET_MANAGER -> management(m);
            case STAFF -> staff(m);
            case DRIVER -> driver(m, p);
            case CUSTOMER -> customer(m, p);
        }
        return m;
    }

    public static BigDecimal bd(Object o) { return o instanceof BigDecimal b ? b : new BigDecimal(String.valueOf(o)); }

    private void management(Map<String, Object> m) {
        List<Object[]> rev = bookings.revenuePerBranch(Booking.Status.COMPLETED);
        List<Map<String, Object>> perBranch = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (Object[] r : rev) {
            BigDecimal amount = bd(r[1]);
            total = total.add(amount);
            perBranch.add(Map.of("branch", String.valueOf(r[0]), "revenue", amount, "rentals", ((Number) r[2]).longValue()));
        }
        m.put("revenuePerBranch", perBranch);
        m.put("totalRevenue", total);
        m.put("activeRentals", bookings.countByStatus(Booking.Status.ACTIVE));
        m.put("lateRentals", bookings.findByStatusAndEndDateBefore(Booking.Status.ACTIVE, LocalDateTime.now()).size());
        m.put("totalBookings", bookings.count());

        List<Map<String, Object>> top = new ArrayList<>();
        for (Object[] r : bookings.mostRented(Booking.Status.CANCELLED)) {
            if (top.size() == 5) break;
            top.add(Map.of("vehicle", r[0] + " " + r[1] + " (" + r[2] + ")", "rentals", ((Number) r[3]).longValue()));
        }
        m.put("mostRentedVehicles", top);

        List<Vehicle> fleet = vehicles.findByRetiredFalse();
        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (Vehicle.Status s : Vehicle.Status.values()) byStatus.put(s.name(), fleet.stream().filter(v -> v.getStatus() == s).count());
        long inUse = byStatus.get("RENTED") + byStatus.get("BOOKED");
        m.put("fleetSize", fleet.size());
        m.put("vehiclesByStatus", byStatus);
        m.put("fleetUsagePercent", fleet.isEmpty() ? 0 : Math.round(inUse * 1000.0 / fleet.size()) / 10.0);
        m.put("pendingMaintenance", maintenanceRepo.countByStatusNot(Maintenance.Status.COMPLETED));
        m.put("dueMaintenance", maintenance.list(null, true));
        m.put("openComplaints", complaints.countByStatus(Complaint.Status.OPEN));
        m.put("averageRating", feedback.findAll().stream().mapToInt(Feedback::getRating).average().orElse(0));
    }

    private void staff(Map<String, Object> m) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime dayStart = LocalDate.now().atStartOfDay(), dayEnd = dayStart.plusDays(1);
        m.put("pendingVerifications", docs.countByStatus(Document.Status.PENDING));
        m.put("pickupsToday", bookings.findByStatusAndStartDateBetween(Booking.Status.CONFIRMED, dayStart, dayEnd).size());
        m.put("returnsDueToday", bookings.findByStatusAndEndDateBetween(Booking.Status.ACTIVE, now, dayEnd).size());
        m.put("activeRentals", bookings.countByStatus(Booking.Status.ACTIVE));
        m.put("lateRentals", bookings.findByStatusAndEndDateBefore(Booking.Status.ACTIVE, now).size());
        m.put("upcomingBookings", bookings.countByStatus(Booking.Status.CONFIRMED));
        m.put("openComplaints", complaints.countByStatus(Complaint.Status.OPEN));
    }

    private void driver(Map<String, Object> m, AppPrincipal p) {
        Driver d = drivers.findById(p.getId()).orElseThrow(() -> new ResourceNotFoundException("Driver not found"));
        m.put("available", d.isAvailable());
        m.put("upcomingTrips", bookings.countByDriverIdAndStatus(p.getId(), Booking.Status.CONFIRMED));
        m.put("activeTrips", bookings.countByDriverIdAndStatus(p.getId(), Booking.Status.ACTIVE));
        m.put("completedTrips", bookings.countByDriverIdAndStatus(p.getId(), Booking.Status.COMPLETED));
    }

    private void customer(Map<String, Object> m, AppPrincipal p) {
        Customer c = customers.findById(p.getId()).orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        m.put("upcomingBookings", bookings.countByCustomerIdAndStatus(p.getId(), Booking.Status.CONFIRMED));
        m.put("activeRentals", bookings.countByCustomerIdAndStatus(p.getId(), Booking.Status.ACTIVE));
        m.put("completedRentals", bookings.countByCustomerIdAndStatus(p.getId(), Booking.Status.COMPLETED));
        m.put("totalSpent", bookings.totalBilledForCustomer(p.getId(), Booking.Status.COMPLETED));
        m.put("verified", verification.isVerified(p.getId()));
        m.put("blacklisted", c.isBlacklisted());
    }
}
