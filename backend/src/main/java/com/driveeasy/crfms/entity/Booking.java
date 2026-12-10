package com.driveeasy.crfms.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.*;
import java.time.*;

@Entity @Table(name = "bookings") @Getter @Setter
public class Booking {
    public enum Status { CONFIRMED, ACTIVE, COMPLETED, CANCELLED }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "customer_id") private Customer customer;
    @ManyToOne(optional = false) @JoinColumn(name = "vehicle_id") private Vehicle vehicle;
    @ManyToOne(optional = false) @JoinColumn(name = "pickup_branch_id") private Branch pickupBranch;
    @ManyToOne(optional = false) @JoinColumn(name = "return_branch_id") private Branch returnBranch;
    @Column(nullable = false) private LocalDateTime startDate;
    @Column(nullable = false) private LocalDateTime endDate;
    private boolean withDriver;
    @ManyToOne @JoinColumn(name = "driver_id") private Driver driver;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Status status = Status.CONFIRMED;
    @Column(nullable = false, precision = 12, scale = 2) private BigDecimal dailyRate;
    @Column(nullable = false, precision = 12, scale = 2) private BigDecimal rentAmount;
    @Column(nullable = false, precision = 12, scale = 2) private BigDecimal depositAmount;
    private boolean depositPaid;
    private String paymentReference;
    private boolean agreementAccepted;
    private LocalDateTime agreementAcceptedAt;
    private Long agreementAcceptedBy;
    private LocalDateTime pickedUpAt;
    private LocalDateTime returnedAt;
    @Column(precision = 12, scale = 2) private BigDecimal totalBilled;
    @Column(precision = 12, scale = 2) private BigDecimal balanceDue;   // > 0 customer owes, < 0 refund due
    private LocalDateTime createdAt = LocalDateTime.now();
}
