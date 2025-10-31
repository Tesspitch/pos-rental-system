package com.tesspitch.pos_rental_system.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String firstName;
    private String lastName;

    @Column(unique = true, nullable = false)
    private String email;

    private String password;

    private String phone;
    private LocalDate birthDate;
    private String shopType;

    @Embedded
    private Address address;

    @Enumerated(EnumType.STRING)
    private Role role = Role.ROLE_CUSTOMER;
}
