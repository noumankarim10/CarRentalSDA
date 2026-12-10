package com.driveeasy.crfms.repository;
import com.driveeasy.crfms.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.time.*;
import java.util.*;

public interface VehicleRepository extends JpaRepository<Vehicle, Long>, JpaSpecificationExecutor<Vehicle> {
    /** Row lock used by the booking service so two requests can never book the same vehicle at once. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from Vehicle v where v.id = :id")
    Optional<Vehicle> findByIdForUpdate(@Param("id") Long id);
    List<Vehicle> findByRetiredFalse();
    boolean existsByPlateNumberIgnoreCase(String plateNumber);
    long countByBranchId(Long branchId);
    long countByCategoryId(Long categoryId);
}
