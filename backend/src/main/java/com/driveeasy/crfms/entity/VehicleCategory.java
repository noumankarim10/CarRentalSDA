package com.driveeasy.crfms.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.*;
import java.time.*;

@Entity @Table(name = "vehicle_categories") @Getter @Setter
public class VehicleCategory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true) private String name;
    private String description;
    @Column(nullable = false, precision = 12, scale = 2) private BigDecimal dailyRate;
}
