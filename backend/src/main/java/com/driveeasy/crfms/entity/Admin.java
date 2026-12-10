package com.driveeasy.crfms.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.*;
import java.time.*;

@Entity @DiscriminatorValue("ADMIN")
public class Admin extends User {
    @Override public Role getRole() { return Role.ADMIN; }
}
