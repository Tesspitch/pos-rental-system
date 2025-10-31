package com.tesspitch.pos_rental_system.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "customer_reports")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerReport {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private OrderItem orderItem; // optional link to order item

    private String customerName;
    private String customerEmail;
    private String productSku;
    private String message;

    private String status = "OPEN"; // OPEN, IN_PROGRESS, RESOLVED

    private LocalDateTime createdAt = LocalDateTime.now();
}
