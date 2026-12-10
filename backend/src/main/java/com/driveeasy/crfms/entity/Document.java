package com.driveeasy.crfms.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.*;
import java.time.*;

/** Customer verification upload (CNIC or driving licence). */
@Entity @Table(name = "documents") @Getter @Setter
public class Document {
    public enum Type { CNIC, LICENSE }
    public enum Status { PENDING, APPROVED, REJECTED }
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "customer_id") private Customer customer;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Type type;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Status status = Status.PENDING;
    @Column(length = 500) private String filePath;
    private String originalName;
    @Column(length = 500) private String reviewNote;
    private String reviewedBy;
    private LocalDateTime uploadedAt = LocalDateTime.now();
}
