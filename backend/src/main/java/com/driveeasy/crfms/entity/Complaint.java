package com.driveeasy.crfms.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.*;
import java.time.*;

@Entity @Table(name = "complaints") @Getter @Setter
public class Complaint {
    public enum Status { OPEN, RESOLVED }
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "customer_id") private Customer customer;
    @ManyToOne @JoinColumn(name = "booking_id") private Booking booking;
    @Column(nullable = false) private String subject;
    @Column(columnDefinition = "TEXT") private String description;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Status status = Status.OPEN;
    @Column(length = 1000) private String resolution;
    private String resolvedBy;
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime resolvedAt;
}
