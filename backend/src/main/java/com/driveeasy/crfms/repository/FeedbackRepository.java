package com.driveeasy.crfms.repository;
import com.driveeasy.crfms.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.time.*;
import java.util.*;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    boolean existsByBookingId(Long bookingId);
    List<Feedback> findAllByOrderByCreatedAtDesc();
    List<Feedback> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
}
