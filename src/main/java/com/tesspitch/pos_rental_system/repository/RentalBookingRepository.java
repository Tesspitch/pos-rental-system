package com.tesspitch.pos_rental_system.repository;

import com.tesspitch.pos_rental_system.model.RentalBooking;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;

public interface RentalBookingRepository extends JpaRepository<RentalBooking, Long> {

    @Query("SELECT COALESCE(SUM(rb.quantity),0) FROM RentalBooking rb WHERE rb.product.id = :productId AND rb.startDate <= :endDate AND rb.endDate >= :startDate")
    Integer sumBookedQuantityForPeriod(@Param("productId") Long productId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}
