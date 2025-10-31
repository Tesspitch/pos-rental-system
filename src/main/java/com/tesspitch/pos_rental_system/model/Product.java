package com.tesspitch.pos_rental_system.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "products")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String sku;

    private String name;

    private BigDecimal priceForRent;
    private BigDecimal priceForPurchase;
    private BigDecimal deposit;

    private String category; // e.g., CLOUD, MPOS, KIOSK, TABLET

    private String description;

    private Integer stock = 0; // simple stock count
}
