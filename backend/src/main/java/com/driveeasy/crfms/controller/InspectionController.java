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

@RestController @RequestMapping("/api/inspections") @RequiredArgsConstructor
public class InspectionController {
    private final InspectionService inspections;

    @PreAuthorize("hasAnyRole('STAFF','ADMIN')") @PostMapping(value = "/pickup", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<InspectionDto> pickup(@AuthenticationPrincipal AppPrincipal me, @RequestParam Long bookingId, @RequestParam int fuelPercent,
                                                @RequestParam int odometerKm, @RequestParam(defaultValue = "false") boolean newDamage,
                                                @RequestParam(required = false) String notes,
                                                @RequestParam(value = "photos", required = false) List<MultipartFile> photos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(inspections.pickup(me, bookingId, fuelPercent, odometerKm, newDamage, notes, photos));
    }

    @PreAuthorize("hasAnyRole('STAFF','ADMIN')") @PostMapping(value = "/return", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public InvoiceDto returnVehicle(@AuthenticationPrincipal AppPrincipal me, @RequestParam Long bookingId, @RequestParam int fuelPercent,
                                    @RequestParam int odometerKm, @RequestParam(defaultValue = "false") boolean newDamage,
                                    @RequestParam(required = false) String notes,
                                    @RequestParam(value = "photos", required = false) List<MultipartFile> photos,
                                    @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime returnedAt,
                                    @RequestParam(required = false) Long returnBranchId) {
        return inspections.returnVehicle(me, bookingId, fuelPercent, odometerKm, newDamage, notes, photos, returnedAt, returnBranchId);
    }
}
