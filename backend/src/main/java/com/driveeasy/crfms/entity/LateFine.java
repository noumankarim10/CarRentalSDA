package com.driveeasy.crfms.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.*;
import java.time.*;

@Entity @DiscriminatorValue("LATE")
public class LateFine extends Charge {
    protected LateFine() { }
    public LateFine(Booking booking, BigDecimal quantity, BigDecimal unitPrice) { super(booking, "Late return (hours x Rs/hour)", quantity, unitPrice); }
    @Override public String getLabel() { return "Late fine"; }
}
