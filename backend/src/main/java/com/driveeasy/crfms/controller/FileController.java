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

/** Serves uploads. Vehicle photos are public; CNIC/licence scans are staff/admin only; inspection photos need a login. */
@RestController @RequestMapping("/api/files") @RequiredArgsConstructor
public class FileController {
    private final FileStorageService files;

    @GetMapping("/{category}/{name}")
    public ResponseEntity<org.springframework.core.io.Resource> get(@PathVariable String category, @PathVariable String name, @AuthenticationPrincipal AppPrincipal me) {
        if (!Set.of("vehicles", "documents", "inspections").contains(category)) throw new com.driveeasy.crfms.exception.ResourceNotFoundException("File not found");
        if (!category.equals("vehicles")) {
            if (me == null) throw new org.springframework.security.access.AccessDeniedException("login required");
            boolean staff = me.getRole() == Role.STAFF || me.getRole() == Role.ADMIN;
            if (category.equals("documents") && !staff) throw new org.springframework.security.access.AccessDeniedException("not allowed");
        }
        org.springframework.core.io.Resource r = files.load(category, name);
        return ResponseEntity.ok().contentType(MediaTypeFactory.getMediaType(r).orElse(MediaType.APPLICATION_OCTET_STREAM)).body(r);
    }
}
