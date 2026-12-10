package com.driveeasy.crfms.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.*;
import java.time.*;

@Entity @Table(name = "maintenance_records") @Getter @Setter
public class Maintenance {
    public enum Status { SCHEDULED, IN_PROGRESS, COMPLETED }
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "vehicle_id") private Vehicle vehicle;
    private String description;
    private LocalDate dueDate;          // service by date ...
    private Integer dueKm;              // ... or by odometer reading
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Status status = Status.SCHEDULED;
    @Column(precision = 12, scale = 2) private BigDecimal cost;
    @Column(length = 1000) private String notes;
    private Integer odometerAtService;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt = LocalDateTime.now();
}
