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

@RestController @RequestMapping("/api/admin") @RequiredArgsConstructor
public class AdminController {
    private final AdminService admin;
    private final VehicleService vehicles;

    // ---- branches
    @PreAuthorize("hasRole('ADMIN')") @PostMapping("/branches")
    public ResponseEntity<BranchDto> createBranch(@Valid @RequestBody BranchRequest r) { return ResponseEntity.status(HttpStatus.CREATED).body(admin.createBranch(r)); }
    @PreAuthorize("hasRole('ADMIN')") @PutMapping("/branches/{id}")
    public BranchDto updateBranch(@PathVariable Long id, @Valid @RequestBody BranchRequest r) { return admin.updateBranch(id, r); }
    @PreAuthorize("hasRole('ADMIN')") @DeleteMapping("/branches/{id}")
    public Map<String, String> deleteBranch(@PathVariable Long id) { admin.deleteBranch(id); return Map.of("message", "Branch removed"); }

    // ---- categories & rental rates
    @PreAuthorize("hasRole('ADMIN')") @PostMapping("/categories")
    public ResponseEntity<CategoryDto> createCategory(@Valid @RequestBody CategoryRequest r) { return ResponseEntity.status(HttpStatus.CREATED).body(admin.createCategory(r)); }
    @PreAuthorize("hasRole('ADMIN')") @PutMapping("/categories/{id}")
    public CategoryDto updateCategory(@PathVariable Long id, @Valid @RequestBody CategoryRequest r) { return admin.updateCategory(id, r); }
    @PreAuthorize("hasRole('ADMIN')") @DeleteMapping("/categories/{id}")
    public Map<String, String> deleteCategory(@PathVariable Long id) { admin.deleteCategory(id); return Map.of("message", "Category deleted"); }

    // ---- vehicles (Admin + Fleet Manager). Status is not accepted here: it is derived automatically.
    @PreAuthorize("hasAnyRole('ADMIN','FLEET_MANAGER')") @GetMapping("/vehicles")
    public List<VehicleDto> listVehicles() { return vehicles.listAll(); }
    @PreAuthorize("hasAnyRole('ADMIN','FLEET_MANAGER')") @PostMapping("/vehicles")
    public ResponseEntity<VehicleDto> createVehicle(@Valid @RequestBody VehicleRequest r) { return ResponseEntity.status(HttpStatus.CREATED).body(vehicles.create(r)); }
    @PreAuthorize("hasAnyRole('ADMIN','FLEET_MANAGER')") @PutMapping("/vehicles/{id}")
    public VehicleDto updateVehicle(@PathVariable Long id, @Valid @RequestBody VehicleRequest r) { return vehicles.update(id, r); }
    @PreAuthorize("hasAnyRole('ADMIN','FLEET_MANAGER')") @DeleteMapping("/vehicles/{id}")
    public Map<String, String> deleteVehicle(@PathVariable Long id) { vehicles.remove(id); return Map.of("message", "Vehicle removed"); }
    @PreAuthorize("hasAnyRole('ADMIN','FLEET_MANAGER')") @PostMapping(value = "/vehicles/{id}/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public VehicleDto uploadPhoto(@PathVariable Long id, @RequestParam("file") MultipartFile file) { return vehicles.uploadPhoto(id, file); }

    // ---- users
    @PreAuthorize("hasRole('ADMIN')") @GetMapping("/users")
    public List<UserDto> users() { return admin.users(); }
    @PreAuthorize("hasRole('ADMIN')") @PostMapping("/users")
    public ResponseEntity<UserDto> createUser(@Valid @RequestBody CreateUserRequest r) { return ResponseEntity.status(HttpStatus.CREATED).body(admin.createUser(r)); }
    @PreAuthorize("hasRole('ADMIN')") @PutMapping("/users/{id}")
    public UserDto updateUser(@PathVariable Long id, @RequestBody UpdateUserRequest r, @AuthenticationPrincipal AppPrincipal me) { return admin.updateUser(id, r, me.getId()); }
}
