package com.driveeasy.crfms.repository;
import com.driveeasy.crfms.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.time.*;
import java.util.*;

public interface ChargeRepository extends JpaRepository<Charge, Long> {
    List<Charge> findByBookingIdOrderByIdAsc(Long bookingId);
}
