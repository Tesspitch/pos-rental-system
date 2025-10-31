package com.tesspitch.pos_rental_system.repository;

import com.tesspitch.pos_rental_system.model.CustomerReport;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerReportRepository extends JpaRepository<CustomerReport, Long> {

}
