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

@RestController @RequestMapping("/api/bookings") @RequiredArgsConstructor
public class BookingController {
    private final BookingService bookings;
    private final ReportService reports;
    private final InspectionService inspections;

    @PreAuthorize("hasAnyRole('STAFF','ADMIN','FLEET_MANAGER')") @GetMapping
    public List<BookingDto> all(@RequestParam(required = false) String status) { return bookings.all(status); }

    @PreAuthorize("hasRole('CUSTOMER')") @GetMapping("/my")
    public List<BookingDto> mine(@AuthenticationPrincipal AppPrincipal me) { return bookings.mine(me.getId()); }

    @PreAuthorize("hasRole('CUSTOMER')") @PostMapping
    public ResponseEntity<BookingDto> create(@AuthenticationPrincipal AppPrincipal me, @Valid @RequestBody CreateBookingRequest r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookings.create(me.getId(), r));
    }

    @PreAuthorize("hasAnyRole('CUSTOMER','STAFF','ADMIN')") @PostMapping("/{id}/cancel")
    public BookingDto cancel(@PathVariable Long id, @AuthenticationPrincipal AppPrincipal me) { return bookings.cancel(id, me); }

    @PreAuthorize("hasRole('CUSTOMER')") @PostMapping("/{id}/accept-agreement")
    public BookingDto accept(@PathVariable Long id, @AuthenticationPrincipal AppPrincipal me) { return bookings.acceptAgreement(id, me); }

    @PreAuthorize("hasAnyRole('CUSTOMER','STAFF','ADMIN','FLEET_MANAGER')") @GetMapping("/{id}/invoice")
    public ResponseEntity<?> invoice(@PathVariable Long id, @RequestParam(required = false) String format, @AuthenticationPrincipal AppPrincipal me) {
        InvoiceDto inv = bookings.invoice(id, me);
        if ("pdf".equalsIgnoreCase(format)) {
            return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + inv.invoiceNumber() + ".pdf\"").body(reports.invoicePdf(inv));
        }
        return ResponseEntity.ok(inv);
    }

    @PreAuthorize("hasAnyRole('STAFF','ADMIN','FLEET_MANAGER')") @GetMapping("/{id}/inspections")
    public List<InspectionDto> inspections(@PathVariable Long id) { return this.inspections.forBooking(id); }
}
