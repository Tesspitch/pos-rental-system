package com.tesspitch.pos_rental_system.repository;

import com.tesspitch.pos_rental_system.model.DispatchReturn;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DispatchReturnRepository extends JpaRepository<DispatchReturn, Long> {
    List<DispatchReturn> findByStatus(DispatchReturn.Status status);
    java.util.List<DispatchReturn> findByOrderId(Long orderId);
    boolean existsByOrderId(Long orderId);
}
