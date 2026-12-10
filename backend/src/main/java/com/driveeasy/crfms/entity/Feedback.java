package com.driveeasy.crfms.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.*;
import java.time.*;

@Entity @Table(name = "feedback") @Getter @Setter
public class Feedback {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "booking_id") private Booking booking;
    @ManyToOne(optional = false) @JoinColumn(name = "customer_id") private Customer customer;
    private int rating;
    @Column(name = "comment_text", length = 1000) private String comment;
    private LocalDateTime createdAt = LocalDateTime.now();
}
