package com.driveeasy.crfms.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.*;
import java.time.*;

/** Abstract root of the user hierarchy (single table, discriminator column "role"). */
@Entity @Table(name = "users")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "role", discriminatorType = DiscriminatorType.STRING, length = 20)
@Getter @Setter
public abstract class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false) private String fullName;
    @Column(nullable = false, unique = true) private String email;
    @Column(nullable = false) private String passwordHash;
    private String phone;
    private LocalDate dateOfBirth;
    private boolean active = true;
    private LocalDateTime createdAt = LocalDateTime.now();

    /** Polymorphic role used for Spring Security authorities. */
    public abstract Role getRole();
}
