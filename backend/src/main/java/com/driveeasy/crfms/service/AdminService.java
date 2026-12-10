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

import org.springframework.security.crypto.password.PasswordEncoder;

/** Admin CRUD for branches, vehicle categories (incl. rental rates) and user accounts. */
@Service @RequiredArgsConstructor
public class AdminService {
    private final BranchRepository branches;
    private final CategoryRepository categories;
    private final VehicleRepository vehicles;
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final VerificationService verification;

    // ---- branches
    @Transactional(readOnly = true) public List<BranchDto> branches() { return branches.findByActiveTrueOrderByCityAscNameAsc().stream().map(BranchDto::from).toList(); }
    @Transactional public BranchDto createBranch(BranchRequest r) { return BranchDto.from(branches.save(apply(new Branch(), r))); }
    @Transactional public BranchDto updateBranch(Long id, BranchRequest r) { return BranchDto.from(branches.save(apply(branch(id), r))); }
    @Transactional public void deleteBranch(Long id) {
        Branch b = branch(id);
        if (vehicles.countByBranchId(id) > 0) throw new BadRequestException("Branch still has vehicles assigned - move them first");
        b.setActive(false);
        branches.save(b);
    }
    private Branch branch(Long id) { return branches.findById(id).orElseThrow(() -> new ResourceNotFoundException("Branch not found")); }
    private Branch apply(Branch b, BranchRequest r) { b.setName(r.name()); b.setCity(r.city()); b.setAddress(r.address()); b.setPhone(r.phone()); return b; }

    // ---- categories / rental rates
    @Transactional(readOnly = true) public List<CategoryDto> categories() { return categories.findAll().stream().map(CategoryDto::from).toList(); }
    @Transactional public CategoryDto createCategory(CategoryRequest r) {
        if (categories.existsByNameIgnoreCase(r.name())) throw new ConflictException("Category already exists");
        return CategoryDto.from(categories.save(apply(new VehicleCategory(), r)));
    }
    @Transactional public CategoryDto updateCategory(Long id, CategoryRequest r) { return CategoryDto.from(categories.save(apply(category(id), r))); }
    @Transactional public void deleteCategory(Long id) {
        VehicleCategory c = category(id);
        if (vehicles.countByCategoryId(id) > 0) throw new BadRequestException("Category is used by vehicles and cannot be deleted");
        categories.delete(c);
    }
    private VehicleCategory category(Long id) { return categories.findById(id).orElseThrow(() -> new ResourceNotFoundException("Category not found")); }
    private VehicleCategory apply(VehicleCategory c, CategoryRequest r) { c.setName(r.name()); c.setDescription(r.description()); c.setDailyRate(r.dailyRate()); return c; }

    // ---- users
    @Transactional(readOnly = true)
    public List<UserDto> users() { return users.findAllByOrderByIdAsc().stream().map(u -> UserDto.from(u, u instanceof Customer && verification.isVerified(u.getId()))).toList(); }

    @Transactional
    public UserDto createUser(CreateUserRequest r) {
        String email = r.email().trim().toLowerCase();
        if (users.existsByEmail(email)) throw new ConflictException("An account with this email already exists");
        User u = switch (r.role()) {
            case CUSTOMER -> new Customer();
            case STAFF -> {
                BranchStaff s = new BranchStaff();
                if (r.branchId() != null) s.setBranch(branch(r.branchId()));
                yield s;
            }
            case DRIVER -> { Driver d = new Driver(); d.setDriverLicenseNo(r.driverLicenseNo()); yield d; }
            case FLEET_MANAGER -> new FleetManager();
            case ADMIN -> new Admin();
        };
        u.setFullName(r.fullName().trim()); u.setEmail(email); u.setPasswordHash(encoder.encode(r.password()));
        u.setPhone(r.phone()); u.setDateOfBirth(r.dateOfBirth());
        return UserDto.from(users.save(u), false);
    }

    @Transactional
    public UserDto updateUser(Long id, UpdateUserRequest r, Long actingAdminId) {
        User u = users.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (r.fullName() != null && !r.fullName().isBlank()) u.setFullName(r.fullName());
        if (r.phone() != null) u.setPhone(r.phone());
        if (r.active() != null) {
            if (!r.active() && u.getId().equals(actingAdminId)) throw new BadRequestException("You cannot deactivate your own account");
            u.setActive(r.active());
        }
        if (r.branchId() != null && u instanceof BranchStaff s) s.setBranch(branch(r.branchId()));
        return UserDto.from(users.save(u), u instanceof Customer && verification.isVerified(id));
    }
}
