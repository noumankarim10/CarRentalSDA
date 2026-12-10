package com.driveeasy.crfms.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.*;
import java.time.*;

/** Abstract vehicle (single table, discriminator column "vehicle_type"). Status is system-managed only. */
@Entity @Table(name = "vehicles")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "vehicle_type", discriminatorType = DiscriminatorType.STRING, length = 20)
@Getter @Setter
public abstract class Vehicle {
    public enum Status { AVAILABLE, BOOKED, RENTED, MAINTENANCE }
    public enum Transmission { MANUAL, AUTOMATIC }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false) private String make;
    @Column(nullable = false) private String model;
    @Column(nullable = false, unique = true) private String plateNumber;
    private Integer modelYear;
    private String color;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Transmission transmission;
    @ManyToOne(optional = false) @JoinColumn(name = "category_id") private VehicleCategory category;
    @ManyToOne(optional = false) @JoinColumn(name = "branch_id") private Branch branch;
    @Column(precision = 12, scale = 2) private BigDecimal dailyRate;   // optional override of the category rate
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Status status = Status.AVAILABLE;
    private int odometerKm;
    private Integer serviceIntervalKm;
    @Column(length = 500) private String photoUrl;
    private boolean retired;

    public abstract String getVehicleType();
    public BigDecimal getEffectiveRate() { return dailyRate != null ? dailyRate : category.getDailyRate(); }
    public String label() { return make + " " + model; }
}
