package com.driveeasy.crfms.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.*;
import java.time.*;

/** Abstract billing line (single table, discriminator column "charge_type"). */
@Entity @Table(name = "charges")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "charge_type", discriminatorType = DiscriminatorType.STRING, length = 20)
@Getter @Setter
public abstract class Charge {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "booking_id") private Booking booking;
    private String description;
    @Column(precision = 12, scale = 2) private BigDecimal quantity;
    @Column(precision = 12, scale = 2) private BigDecimal unitPrice;
    @Column(nullable = false, precision = 12, scale = 2) private BigDecimal amount;

    protected Charge() { }
    protected Charge(Booking booking, String description, BigDecimal quantity, BigDecimal unitPrice) {
        this.booking = booking; this.description = description;
        this.quantity = quantity; this.unitPrice = unitPrice;
        this.amount = quantity.multiply(unitPrice).setScale(2, RoundingMode.HALF_UP);
    }
    /** Short label shown on the invoice. */
    public abstract String getLabel();
}
