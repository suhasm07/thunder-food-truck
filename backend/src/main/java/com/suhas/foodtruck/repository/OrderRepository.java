package com.suhas.foodtruck.repository;

import com.suhas.foodtruck.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    // Custom query methods

    /**
     * Find order by order number
     * SQL: SELECT * FROM orders WHERE order_number = ?
     */
    Optional<Order> findByOrderNumber(String orderNumber);

    /**
     * Find all orders with a specific status, sorted by creation time
     * SQL: SELECT * FROM orders WHERE status = ? ORDER BY created_at ASC
     */
    List<Order> findByStatusOrderByCreatedAtAsc(String status);

    /**
     * Find all orders with multiple statuses (e.g., PENDING or PREPARING)
     * SQL: SELECT * FROM orders WHERE status IN (?, ?) ORDER BY created_at ASC
     */
    List<Order> findByStatusInOrderByCreatedAtAsc(List<String> statuses);

    /**
     * Find all orders sorted by creation time (newest first)
     * SQL: SELECT * FROM orders ORDER BY created_at DESC
     */
    List<Order> findAllByOrderByCreatedAtDesc();

    /**
     * Find orders by customer name
     * SQL: SELECT * FROM orders WHERE customer_name = ?
     */
    List<Order> findByCustomerName(String customerName);

    /**
     * Find orders by customer name (case-insensitive, partial match)
     * SQL: SELECT * FROM orders WHERE customer_name LIKE %?%
     */
    List<Order> findByCustomerNameContainingIgnoreCase(String customerName);
}
