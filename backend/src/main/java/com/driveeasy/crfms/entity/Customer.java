package com.driveeasy.crfms.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.*;
import java.time.*;

@Entity @DiscriminatorValue("CUSTOMER") @Getter @Setter
public class Customer extends User {
    private String licenseNumber;
    private LocalDate licenseExpiry;
    private boolean blacklisted;
    private String blacklistReason;

    @Override public Role getRole() { return Role.CUSTOMER; }
    public int ageOn(LocalDate d) { return getDateOfBirth() == null ? 0 : Period.between(getDateOfBirth(), d).getYears(); }
    public boolean licenseValidOn(LocalDate d) { return licenseExpiry != null && !licenseExpiry.isBefore(d); }
}
