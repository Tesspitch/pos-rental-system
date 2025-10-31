package com.tesspitch.pos_rental_system.repository;

import com.tesspitch.pos_rental_system.model.OrderReport;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderReportRepository extends JpaRepository<OrderReport, Long> {

}
