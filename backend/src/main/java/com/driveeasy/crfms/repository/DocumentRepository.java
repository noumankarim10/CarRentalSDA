package com.driveeasy.crfms.repository;
import com.driveeasy.crfms.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.time.*;
import java.util.*;

public interface DocumentRepository extends JpaRepository<Document, Long> {
    List<Document> findByStatusOrderByUploadedAtAsc(Document.Status status);
    List<Document> findByCustomerIdOrderByUploadedAtDesc(Long customerId);
    boolean existsByCustomerIdAndTypeAndStatus(Long customerId, Document.Type type, Document.Status status);
    long countByStatus(Document.Status status);
}
