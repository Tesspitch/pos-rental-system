package com.tesspitch.pos_rental_system.repository;

import com.tesspitch.pos_rental_system.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderRepository extends JpaRepository<Order, Long> {
	// find orders for a customer's email
	@Query("select o from Order o where o.customer.email = :email order by o.createdAt desc")
	List<Order> findByCustomerEmailOrderByCreatedAtDesc(@Param("email") String email);

}
