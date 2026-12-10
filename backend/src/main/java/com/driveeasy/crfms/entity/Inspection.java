package com.driveeasy.crfms.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.*;
import java.time.*;

@Entity @Table(name = "inspections") @Getter @Setter
public class Inspection {
    public enum Type { PICKUP, RETURN }
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "booking_id") private Booking booking;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Type type;
    private int fuelPercent;
    private int odometerKm;
    private boolean newDamage;
    @Column(length = 1000) private String notes;
    @Column(columnDefinition = "TEXT") private String photoPaths;   // comma-separated relative paths
    private String inspectedBy;
    private LocalDateTime createdAt = LocalDateTime.now();
}
