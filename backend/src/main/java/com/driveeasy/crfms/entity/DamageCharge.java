package com.driveeasy.crfms.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.*;
import java.time.*;

@Entity @DiscriminatorValue("DAMAGE")
public class DamageCharge extends Charge {
    protected DamageCharge() { }
    public DamageCharge(Booking booking, BigDecimal quantity, BigDecimal unitPrice) { super(booking, "New damage logged at return", quantity, unitPrice); }
    @Override public String getLabel() { return "Damage"; }
}
