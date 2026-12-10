package com.driveeasy.crfms.repository;
import com.driveeasy.crfms.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.time.*;
import java.util.*;

public interface ComplaintRepository extends JpaRepository<Complaint, Long> {
    List<Complaint> findAllByOrderByCreatedAtDesc();
    List<Complaint> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
    long countByStatus(Complaint.Status status);
}
