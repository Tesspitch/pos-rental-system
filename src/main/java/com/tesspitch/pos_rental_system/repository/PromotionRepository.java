package com.tesspitch.pos_rental_system.repository;

import com.tesspitch.pos_rental_system.model.Promotion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PromotionRepository extends JpaRepository<Promotion, Long> {
    Promotion findByCode(String code);
}
