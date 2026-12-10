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

@RestController @RequestMapping("/api/drivers") @RequiredArgsConstructor
public class DriverController {
    private final DriverService drivers;

    @PreAuthorize("hasAnyRole('STAFF','ADMIN')") @GetMapping("/available")
    public List<UserDto> available(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
                                   @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        return drivers.available(startDate, endDate);
    }
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')") @PostMapping("/assign")
    public BookingDto assign(@Valid @RequestBody AssignDriverRequest r) { return drivers.assign(r); }

    @PreAuthorize("hasRole('DRIVER')") @GetMapping("/trips")
    public List<BookingDto> trips(@AuthenticationPrincipal AppPrincipal me) { return drivers.trips(me.getId()); }
    @PreAuthorize("hasRole('DRIVER')") @PostMapping("/availability")
    public UserDto availability(@AuthenticationPrincipal AppPrincipal me, @RequestBody AvailabilityRequest r) { return drivers.setAvailability(me.getId(), r.available()); }
}
