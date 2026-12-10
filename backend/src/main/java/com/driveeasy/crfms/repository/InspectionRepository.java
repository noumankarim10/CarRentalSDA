package com.driveeasy.crfms.repository;
import com.driveeasy.crfms.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.time.*;
import java.util.*;

public interface InspectionRepository extends JpaRepository<Inspection, Long> {
    Optional<Inspection> findFirstByBookingIdAndTypeOrderByIdDesc(Long bookingId, Inspection.Type type);
    List<Inspection> findByBookingIdOrderByIdAsc(Long bookingId);
}
