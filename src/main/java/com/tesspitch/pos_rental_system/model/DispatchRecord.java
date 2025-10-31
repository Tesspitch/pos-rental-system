package com.tesspitch.pos_rental_system.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "dispatch_records")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DispatchRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private OrderItem orderItem;

    public enum Type {DISPATCH, RETURN}

    @Enumerated(EnumType.STRING)
    private Type type;

    private String status; // e.g., PENDING, DONE

    private LocalDateTime createdAt = LocalDateTime.now();
}
