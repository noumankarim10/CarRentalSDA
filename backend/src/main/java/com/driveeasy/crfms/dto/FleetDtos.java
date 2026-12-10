package com.driveeasy.crfms.dto;
import com.driveeasy.crfms.entity.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

public final class FleetDtos {
    private FleetDtos() { }

    public record BranchRequest(@NotBlank String name, @NotBlank String city, String address, String phone) { }
    public record BranchDto(Long id, String name, String city, String address, String phone) {
        public static BranchDto from(Branch b) { return new BranchDto(b.getId(), b.getName(), b.getCity(), b.getAddress(), b.getPhone()); }
    }
    public record CategoryRequest(@NotBlank String name, String description, @NotNull @DecimalMin("0.0") BigDecimal dailyRate) { }
    public record CategoryDto(Long id, String name, String description, BigDecimal dailyRate) {
        public static CategoryDto from(VehicleCategory c) { return new CategoryDto(c.getId(), c.getName(), c.getDescription(), c.getDailyRate()); }
    }
    public record VehicleRequest(@NotBlank String make, @NotBlank String model, @NotBlank String plateNumber,
                                 Integer modelYear, String color, @NotNull Vehicle.Transmission transmission,
                                 @NotNull Long categoryId, @NotNull Long branchId, @DecimalMin("0.0") BigDecimal dailyRate,
                                 @Min(0) Integer odometerKm, @Min(0) Integer serviceIntervalKm, String photoUrl) { }
    public record VehicleDto(Long id, String make, String model, String plateNumber, Integer modelYear, String color,
                             String transmission, Long categoryId, String categoryName, Long branchId, String branchName,
                             String city, BigDecimal dailyRate, String status, int odometerKm, Integer serviceIntervalKm,
                             String photoUrl, boolean available) {
        public static VehicleDto from(Vehicle v, boolean available) {
            return new VehicleDto(v.getId(), v.getMake(), v.getModel(), v.getPlateNumber(), v.getModelYear(), v.getColor(),
                    v.getTransmission().name(), v.getCategory().getId(), v.getCategory().getName(), v.getBranch().getId(),
                    v.getBranch().getName(), v.getBranch().getCity(), v.getEffectiveRate(), v.getStatus().name(),
                    v.getOdometerKm(), v.getServiceIntervalKm(), v.getPhotoUrl(), available);
        }
    }
    public record RatesDto(BigDecimal driverPerDay, BigDecimal lateFinePerHour, BigDecimal fuelPerTenPercent, BigDecimal extraKmRate,
                           int freeKmPerDay, BigDecimal damageFlat, BigDecimal differentBranchFee, BigDecimal depositRate) { }
}
