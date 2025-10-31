package com.tesspitch.pos_rental_system.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "order_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Product product;

    private Integer quantity = 1;
    private BigDecimal price = BigDecimal.ZERO; // unit price

    // rental-specific
    private boolean rental = false;
    private Integer rentalMonths = 0;
    private LocalDate rentalStart;
    private LocalDate rentalEnd;
}
