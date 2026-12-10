package com.driveeasy.crfms.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.*;
import java.time.*;

@Entity @DiscriminatorValue("FLEET_MANAGER")
public class FleetManager extends User {
    @Override public Role getRole() { return Role.FLEET_MANAGER; }
}
