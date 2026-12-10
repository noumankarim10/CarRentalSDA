package com.driveeasy.crfms.repository;
import com.driveeasy.crfms.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.time.*;
import java.util.*;

public interface MaintenanceRepository extends JpaRepository<Maintenance, Long> {
    List<Maintenance> findAllByOrderByCreatedAtDesc();
    List<Maintenance> findByVehicleIdOrderByCreatedAtDesc(Long vehicleId);
    List<Maintenance> findByStatusNot(Maintenance.Status status);
    boolean existsByVehicleIdAndStatus(Long vehicleId, Maintenance.Status status);
    long countByStatusNot(Maintenance.Status status);

    @Query("select count(m) from Maintenance m where m.vehicle.id = :vid and (m.status = :inProgress or (m.status = :scheduled and m.dueDate between :from and :to))")
    long countBlockingQuery(@Param("vid") Long vid, @Param("inProgress") Maintenance.Status inProgress,
                            @Param("scheduled") Maintenance.Status scheduled, @Param("from") LocalDate from, @Param("to") LocalDate to);

    /** A vehicle in service, or with service scheduled inside the window, cannot be booked. */
    default long countBlocking(Long vid, LocalDate from, LocalDate to) {
        return countBlockingQuery(vid, Maintenance.Status.IN_PROGRESS, Maintenance.Status.SCHEDULED, from, to);
    }
}
