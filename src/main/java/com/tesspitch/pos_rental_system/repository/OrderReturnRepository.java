package com.tesspitch.pos_rental_system.repository;

import com.tesspitch.pos_rental_system.model.OrderReturn;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderReturnRepository extends JpaRepository<OrderReturn, Long> {
    List<OrderReturn> findByOrderId(Long orderId);
}
