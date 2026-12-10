package com.driveeasy.crfms.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.*;
import java.time.*;

@Entity @DiscriminatorValue("CAR")
public class Car extends Vehicle {
    @Override public String getVehicleType() { return "CAR"; }
}
