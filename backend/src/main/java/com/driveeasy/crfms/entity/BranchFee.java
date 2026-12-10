package com.driveeasy.crfms.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.*;
import java.time.*;

@Entity @DiscriminatorValue("BRANCH")
public class BranchFee extends Charge {
    protected BranchFee() { }
    public BranchFee(Booking booking, BigDecimal quantity, BigDecimal unitPrice) { super(booking, "Return to a different branch", quantity, unitPrice); }
    @Override public String getLabel() { return "Different-branch return"; }
}
