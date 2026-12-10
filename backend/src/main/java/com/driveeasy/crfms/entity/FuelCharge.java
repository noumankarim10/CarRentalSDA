package com.driveeasy.crfms.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.*;
import java.time.*;

@Entity @DiscriminatorValue("FUEL")
public class FuelCharge extends Charge {
    protected FuelCharge() { }
    public FuelCharge(Booking booking, BigDecimal quantity, BigDecimal unitPrice) { super(booking, "Fuel shortfall (per 10% x rate)", quantity, unitPrice); }
    @Override public String getLabel() { return "Fuel shortfall"; }
}
