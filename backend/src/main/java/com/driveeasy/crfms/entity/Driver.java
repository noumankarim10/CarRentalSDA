package com.driveeasy.crfms.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.*;
import java.time.*;

@Entity @DiscriminatorValue("DRIVER") @Getter @Setter
public class Driver extends User {
    private boolean available = true;
    private String driverLicenseNo;
    @Override public Role getRole() { return Role.DRIVER; }
}
