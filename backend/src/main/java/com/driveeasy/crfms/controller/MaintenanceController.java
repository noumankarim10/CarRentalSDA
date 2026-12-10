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

@RestController @RequestMapping("/api/maintenance") @RequiredArgsConstructor
public class MaintenanceController {
    private final MaintenanceService maintenance;

    @PreAuthorize("hasAnyRole('FLEET_MANAGER','ADMIN','STAFF')") @GetMapping
    public List<MaintenanceDto> list(@RequestParam(required = false) Long vehicleId, @RequestParam(defaultValue = "false") boolean dueOnly) { return maintenance.list(vehicleId, dueOnly); }

    @PreAuthorize("hasAnyRole('FLEET_MANAGER','ADMIN')") @PostMapping
    public ResponseEntity<MaintenanceDto> schedule(@Valid @RequestBody MaintenanceRequest r) { return ResponseEntity.status(HttpStatus.CREATED).body(maintenance.schedule(r)); }

    @PreAuthorize("hasAnyRole('FLEET_MANAGER','ADMIN')") @PostMapping("/{id}/start")
    public MaintenanceDto start(@PathVariable Long id) { return maintenance.start(id); }

    @PreAuthorize("hasAnyRole('FLEET_MANAGER','ADMIN')") @PostMapping("/{id}/complete")
    public MaintenanceDto complete(@PathVariable Long id, @Valid @RequestBody(required = false) MaintenanceCompleteRequest r) { return maintenance.complete(id, r); }
}
