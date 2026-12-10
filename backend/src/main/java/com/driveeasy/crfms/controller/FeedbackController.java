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

@RestController @RequestMapping("/api") @RequiredArgsConstructor
public class FeedbackController {
    private final FeedbackService service;

    @PreAuthorize("hasRole('CUSTOMER')") @PostMapping("/feedback")
    public ResponseEntity<FeedbackDto> rate(@AuthenticationPrincipal AppPrincipal me, @Valid @RequestBody FeedbackRequest r) { return ResponseEntity.status(HttpStatus.CREATED).body(service.rate(me.getId(), r)); }
    @PreAuthorize("hasAnyRole('STAFF','ADMIN','FLEET_MANAGER')") @GetMapping("/feedback")
    public List<FeedbackDto> feedback() { return service.all(); }

    @PreAuthorize("hasAnyRole('CUSTOMER','STAFF','ADMIN')") @GetMapping("/complaints")
    public List<ComplaintDto> complaints(@AuthenticationPrincipal AppPrincipal me) { return service.list(me); }
    @PreAuthorize("hasRole('CUSTOMER')") @PostMapping("/complaints")
    public ResponseEntity<ComplaintDto> file(@AuthenticationPrincipal AppPrincipal me, @Valid @RequestBody ComplaintRequest r) { return ResponseEntity.status(HttpStatus.CREATED).body(service.file(me.getId(), r)); }
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')") @PostMapping("/complaints/{id}/resolve")
    public ComplaintDto resolve(@PathVariable Long id, @Valid @RequestBody ResolveRequest r, @AuthenticationPrincipal AppPrincipal me) { return service.resolve(id, r.resolution(), me); }
}
