package com.driveeasy.crfms.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.*;
import java.time.*;

@Entity @DiscriminatorValue("RENT")
public class RentCharge extends Charge {
    protected RentCharge() { }
    public RentCharge(Booking booking, BigDecimal quantity, BigDecimal unitPrice) { super(booking, "Vehicle rent (days x daily rate)", quantity, unitPrice); }
    @Override public String getLabel() { return "Rent"; }
}
