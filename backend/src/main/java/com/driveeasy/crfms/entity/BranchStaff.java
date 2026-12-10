package com.driveeasy.crfms.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.*;
import java.time.*;

@Entity @DiscriminatorValue("STAFF") @Getter @Setter
public class BranchStaff extends User {
    @ManyToOne @JoinColumn(name = "branch_id") private Branch branch;
    @Override public Role getRole() { return Role.STAFF; }
}
