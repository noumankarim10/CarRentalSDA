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

@RestController @RequestMapping("/api/verify") @RequiredArgsConstructor
public class VerificationController {
    private final VerificationService verification;

    @PreAuthorize("hasRole('CUSTOMER')") @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DocumentDto> upload(@AuthenticationPrincipal AppPrincipal me, @RequestParam Document.Type type, @RequestParam("file") MultipartFile file,
                                              @RequestParam(required = false) String licenseNumber,
                                              @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate licenseExpiry) {
        return ResponseEntity.status(HttpStatus.CREATED).body(verification.upload(me.getId(), type, file, licenseNumber, licenseExpiry));
    }
    @PreAuthorize("hasRole('CUSTOMER')") @GetMapping("/my")
    public List<DocumentDto> mine(@AuthenticationPrincipal AppPrincipal me) { return verification.mine(me.getId()); }

    @PreAuthorize("hasAnyRole('STAFF','ADMIN')") @GetMapping("/pending")
    public List<DocumentDto> pending() { return verification.pending(); }
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')") @GetMapping("/customers")
    public List<CustomerVerificationDto> customers() { return verification.customers(); }
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')") @PostMapping("/{docId}/approve")
    public DocumentDto approve(@PathVariable Long docId, @RequestBody(required = false) ReviewRequest r, @AuthenticationPrincipal AppPrincipal me) {
        return verification.review(docId, true, r == null ? null : r.note(), me);
    }
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')") @PostMapping("/{docId}/reject")
    public DocumentDto reject(@PathVariable Long docId, @RequestBody(required = false) ReviewRequest r, @AuthenticationPrincipal AppPrincipal me) {
        return verification.review(docId, false, r == null ? null : r.note(), me);
    }
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')") @PostMapping("/blacklist")
    public Map<String, String> blacklist(@Valid @RequestBody BlacklistRequest r) { verification.blacklist(r); return Map.of("message", r.blacklisted() ? "Customer blacklisted" : "Blacklist lifted"); }
}
