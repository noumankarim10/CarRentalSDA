package com.driveeasy.crfms.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.*;
import java.time.*;

@Entity @Table(name = "notifications") @Getter @Setter
public class Notification {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "user_id") private User user;
    private String type;
    @Column(nullable = false, length = 500) private String message;
    @Column(name = "is_read") private boolean read;
    private String refKey;              // de-duplicates scheduled reminders
    private LocalDateTime createdAt = LocalDateTime.now();
}
