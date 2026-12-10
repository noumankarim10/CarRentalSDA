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

import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;

@Service @RequiredArgsConstructor
public class VehicleService {
    private final VehicleRepository vehicles;
    private final BranchRepository branches;
    private final CategoryRepository categories;
    private final BookingRepository bookings;
    private final AvailabilityService availability;
    private final FileStorageService files;

    /** Search with live availability for the requested window (vehicles booked or in maintenance are excluded). */
    @Transactional(readOnly = true)
    public List<VehicleDto> search(String city, Long branchId, String category, BigDecimal maxPrice, Vehicle.Transmission transmission,
                                   LocalDateTime start, LocalDateTime end, boolean availableOnly) {
        if ((start == null) != (end == null)) throw new BadRequestException("Provide both startDate and endDate");
        if (start != null && !end.isAfter(start)) throw new BadRequestException("endDate must be after startDate");
        Long categoryId = null; String categoryName = null;
        if (category != null && !category.isBlank()) {
            try { categoryId = Long.parseLong(category.trim()); } catch (NumberFormatException e) { categoryName = category.trim().toLowerCase(); }
        }
        final Long fCat = categoryId; final String fCatName = categoryName;
        Specification<Vehicle> spec = (root, q, cb) -> {
            List<Predicate> p = new ArrayList<>();
            p.add(cb.isFalse(root.get("retired")));
            if (city != null && !city.isBlank()) p.add(cb.equal(cb.lower(root.get("branch").get("city")), city.trim().toLowerCase()));
            if (branchId != null) p.add(cb.equal(root.get("branch").get("id"), branchId));
            if (fCat != null) p.add(cb.equal(root.get("category").get("id"), fCat));
            if (fCatName != null) p.add(cb.equal(cb.lower(root.get("category").get("name")), fCatName));
            if (transmission != null) p.add(cb.equal(root.get("transmission"), transmission));
            return cb.and(p.toArray(new Predicate[0]));
        };
        List<VehicleDto> out = new ArrayList<>();
        for (Vehicle v : vehicles.findAll(spec)) {
            if (maxPrice != null && v.getEffectiveRate().compareTo(maxPrice) > 0) continue;
            boolean ok = availability.isAvailable(v, start, end);
            if (availableOnly && !ok) continue;
            out.add(VehicleDto.from(v, ok));
        }
        out.sort(Comparator.comparing(VehicleDto::dailyRate));
        return out;
    }

    @Transactional(readOnly = true)
    public VehicleDto get(Long id, LocalDateTime start, LocalDateTime end) {
        Vehicle v = find(id);
        return VehicleDto.from(v, availability.isAvailable(v, start, end));
    }

    @Transactional(readOnly = true)
    public List<VehicleDto> listAll() { return vehicles.findByRetiredFalse().stream().map(v -> VehicleDto.from(v, v.getStatus() != Vehicle.Status.MAINTENANCE)).toList(); }

    @Transactional
    public VehicleDto create(VehicleRequest r) {
        if (vehicles.existsByPlateNumberIgnoreCase(r.plateNumber())) throw new ConflictException("A vehicle with this plate number already exists");
        Vehicle v = apply(new Car(), r);
        return VehicleDto.from(vehicles.save(v), true);   // status starts AVAILABLE and is system-managed from here on
    }

    @Transactional
    public VehicleDto update(Long id, VehicleRequest r) {
        Vehicle v = find(id);
        if (!v.getPlateNumber().equalsIgnoreCase(r.plateNumber()) && vehicles.existsByPlateNumberIgnoreCase(r.plateNumber()))
            throw new ConflictException("A vehicle with this plate number already exists");
        return VehicleDto.from(vehicles.save(apply(v, r)), v.getStatus() != Vehicle.Status.MAINTENANCE);
    }

    /** "Remove" retires the vehicle (history stays intact); not allowed while it has live bookings. */
    @Transactional
    public void remove(Long id) {
        Vehicle v = find(id);
        if (bookings.existsByVehicleIdAndStatus(id, Booking.Status.ACTIVE) || bookings.existsByVehicleIdAndStatusAndEndDateAfter(id, Booking.Status.CONFIRMED, LocalDateTime.of(2000, 1, 1, 0, 0)))
            throw new BadRequestException("Vehicle has active or upcoming bookings and cannot be removed");
        v.setRetired(true);
        vehicles.save(v);
    }

    @Transactional
    public VehicleDto uploadPhoto(Long id, MultipartFile file) {
        Vehicle v = find(id);
        v.setPhotoUrl(OpsDtos.fileUrl(files.store(file, "vehicles")));
        return VehicleDto.from(vehicles.save(v), true);
    }

    private Vehicle find(Long id) { return vehicles.findById(id).filter(v -> !v.isRetired()).orElseThrow(() -> new ResourceNotFoundException("Vehicle not found")); }

    private Vehicle apply(Vehicle v, VehicleRequest r) {
        v.setMake(r.make()); v.setModel(r.model()); v.setPlateNumber(r.plateNumber().trim().toUpperCase());
        v.setModelYear(r.modelYear()); v.setColor(r.color()); v.setTransmission(r.transmission());
        v.setCategory(categories.findById(r.categoryId()).orElseThrow(() -> new ResourceNotFoundException("Category not found")));
        v.setBranch(branches.findById(r.branchId()).orElseThrow(() -> new ResourceNotFoundException("Branch not found")));
        v.setDailyRate(r.dailyRate());
        if (r.odometerKm() != null) v.setOdometerKm(r.odometerKm());
        v.setServiceIntervalKm(r.serviceIntervalKm());
        if (r.photoUrl() != null) v.setPhotoUrl(r.photoUrl().isBlank() ? null : r.photoUrl());
        return v;
    }
}
