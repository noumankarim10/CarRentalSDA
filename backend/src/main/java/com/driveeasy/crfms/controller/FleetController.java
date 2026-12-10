package com.driveeasy.crfms.controller;
import com.driveeasy.crfms.dto.*;
import com.driveeasy.crfms.dto.AuthDtos.*;
import com.driveeasy.crfms.dto.BookingDtos.*;
import com.driveeasy.crfms.dto.FleetDtos.*;
import com.driveeasy.crfms.dto.OpsDtos.*;
import com.driveeasy.crfms.entity.*;
import com.driveeasy.crfms.security.AppPrincipal;
import com.driveeasy.crfms.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

/** Public read-only fleet catalogue: branches, categories, live-availability vehicle search, billing rates. */
@RestController @RequestMapping("/api") @RequiredArgsConstructor
public class FleetController {
    private final AdminService admin;
    private final VehicleService vehicles;
    private final BillingService billing;

    @GetMapping("/branches") public List<BranchDto> branches() { return admin.branches(); }
    @GetMapping("/categories") public List<CategoryDto> categories() { return admin.categories(); }
    @GetMapping("/billing/rates") public RatesDto rates() { return billing.rates(); }

    @GetMapping("/vehicles")
    public List<VehicleDto> search(@RequestParam(required = false) String city, @RequestParam(required = false) Long branchId,
                                   @RequestParam(required = false) String category, @RequestParam(required = false) BigDecimal maxPrice,
                                   @RequestParam(required = false) Vehicle.Transmission transmission,
                                   @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
                                   @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
                                   @RequestParam(defaultValue = "true") boolean availableOnly) {
        return vehicles.search(city, branchId, category, maxPrice, transmission, startDate, endDate, availableOnly);
    }

    @GetMapping("/vehicles/{id}")
    public VehicleDto vehicle(@PathVariable Long id,
                              @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
                              @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        return vehicles.get(id, startDate, endDate);
    }
}
