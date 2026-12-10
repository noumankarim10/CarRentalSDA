package com.driveeasy.crfms.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.*;
import java.time.*;

@Entity @DiscriminatorValue("DRIVER")
public class DriverCharge extends Charge {
    protected DriverCharge() { }
    public DriverCharge(Booking booking, BigDecimal quantity, BigDecimal unitPrice) { super(booking, "Driver charges (days x Rs/day)", quantity, unitPrice); }
    @Override public String getLabel() { return "Driver"; }
}
