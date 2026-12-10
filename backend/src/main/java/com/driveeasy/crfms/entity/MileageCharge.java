package com.driveeasy.crfms.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.*;
import java.time.*;

@Entity @DiscriminatorValue("MILEAGE")
public class MileageCharge extends Charge {
    protected MileageCharge() { }
    public MileageCharge(Booking booking, BigDecimal quantity, BigDecimal unitPrice) { super(booking, "Extra kilometres over free allowance", quantity, unitPrice); }
    @Override public String getLabel() { return "Extra mileage"; }
}
