package com.tesspitch.pos_rental_system.config;

import com.tesspitch.pos_rental_system.model.Role;
import com.tesspitch.pos_rental_system.model.User;
import com.tesspitch.pos_rental_system.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;


@Configuration // ระบุว่าเป็นคลาสคอนฟิกของ Spring 
public class DataInitializer {

    @Bean   // ประกาศ bean ที่คืนค่าเป็น CommandLineRunner
    CommandLineRunner init(UserRepository userRepository, PasswordEncoder passwordEncoder,
                           @Value("${app.initial.admin.email}") String adminEmail,
                           @Value("${app.initial.admin.password}") String adminPassword) {
        return args -> {
            userRepository.findByEmail(adminEmail).orElseGet(() -> {
                User admin = new User();
                admin.setEmail(adminEmail);
                admin.setPassword(passwordEncoder.encode(adminPassword));
                admin.setFirstName("System");
                admin.setLastName("Admin");
                admin.setRole(Role.ROLE_ADMIN);
                return userRepository.save(admin);
            });
        };
    }
}
