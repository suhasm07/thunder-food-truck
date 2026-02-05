package com.suhas.foodtruck.service;

import com.suhas.foodtruck.model.Order;
import com.suhas.foodtruck.model.OrderItem;
import com.suhas.foodtruck.repository.MenuItemRepository;
import com.suhas.foodtruck.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private MenuItemRepository menuItemRepository;

    /**
     * Create a new order
     * Generates order number, calculates total, and saves to database
     */
    @Transactional
    public Order createOrder(Order order) {
        // Validate customer name
        if(order.getCustomerName() == null || order.getCustomerName().trim().isEmpty()) {
            throw new RuntimeException("Customer name is required");
        }

        // Validate order items
        if(order.getOrderItems() == null || order.getOrderItems().isEmpty()) {
            throw new RuntimeException("Order must contain at least one item");
        }

        // Generate unique order number
        String orderNumber = generateOrderNumber();
        order.setOrderNumber(orderNumber);

        // Set order reference for each order item
        for(OrderItem item: order.getOrderItems()) {
            item.setOrder(order);


            // Validate menu item exists
            if(item.getMenuItem() == null || item.getMenuItem().getId() == null) {
                throw new RuntimeException("Invalid menu item in order");
            }

            // Fetch full menu item details and set price
            var menuItem = menuItemRepository.findById(item.getMenuItem().getId())
                    .orElseThrow(() -> new RuntimeException("Menu item not found"));

            item.setMenuItem(menuItem);
            item.setPrice(menuItem.getPrice());
        }


        // Calculate total price
        double total = calculateOrderTotal(order.getOrderItems());
        order.setTotalPrice(total);

        // Set default status if not provided
        if(order.getStatus() == null || order.getOrderItems().isEmpty()) {
            order.setStatus("PENDING");
        }

        // Save order (cascade will save order items too)
        return orderRepository.save(order);
    }

    /**
     * Get all orders (sorted by newest first)
     */
    public List<Order> getAllOrders() {
        return orderRepository.findAllByOrderByCreatedAtDesc();
    }

    /**
     * Get pending orders (PENDING or PREPARING status)
     * These are orders that need to be shown in the kitchen display
     */
    public List<Order> getPendingOrders() {
        return orderRepository.findByStatusInOrderByCreatedAtAsc(
                Arrays.asList("PENDING", "PREPARING")
        );
    }

    /**
     * Get orders by status
     */
    public List<Order> getOrdersByStatus(String status) {
        return orderRepository.findByStatusOrderByCreatedAtAsc(status);
    }

    /**
     * Get a single order by ID
     */
    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + id));
    }

    /**
     * Get order by order number
     */
    public Order getOrderByOrderNumber(String orderNumber) {
        return orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new RuntimeException("Order not found with number: " + orderNumber));
    }

    /**
     * Update order status (for kitchen display)
     * Valid statuses: PENDING, PREPARING, READY, COMPLETED
     */
    @Transactional
    public Order updateOrderStatus(Long id, String status) {
        // Validate status
        List<String> validStatuses = Arrays.asList("PENDING", "PREPARING", "READY", "COMPLETED");
        if(!validStatuses.contains(status.toUpperCase())) {
            throw new RuntimeException("Invalid status. Must be one of: " + validStatuses);
        }

        Order order = getOrderById(id);
        order.setStatus(status.toUpperCase());
        return orderRepository.save(order);
    }

    /**
     * Get orders by customer name
     */
    public List<Order> getOrdersByCustomerName(String customerName) {
        return orderRepository.findByCustomerNameContainingIgnoreCase(customerName);
    }


    /**
     * Cancel an order (only if status is PENDING)
     */
    @Transactional
    public void cancelOrder(Long id) {
        Order order = getOrderById(id);
        if(!"PENDING".equals(order.getStatus())) {
            throw new RuntimeException("Can only cancel orders with PENDING status");
        }
        orderRepository.deleteById(id);
    }

    /**
     * Get total count of orders
     */
    public long getOrderCount() {
        return orderRepository.count();
    }


    /**
     * Get count of pending orders
     */
    public long getPendingOrderCount() {
        return getPendingOrders().size();
    }

    // ============================================
    // Private Helper Methods
    // ============================================

    /**
     * Generate unique order number
     * Format: ORD-YYMMDDHHMMSS (e.g., ORD-260125143022)
     */
    private String generateOrderNumber() {
        LocalDateTime now = LocalDateTime.now();
        String timestamp = now.format(DateTimeFormatter.ofPattern("yyMMddHHmmss"));
        return "ORD-" + timestamp;
    }

    /**
     * Calculate total price for order items
     */
    private double calculateOrderTotal(List<OrderItem> orderItems) {
        double total = 0.0;
        for (OrderItem item : orderItems) {
            total += item.getPrice() * item.getQuantity();
        }
        return Math.round(total * 100.0) / 100.0; // Round to 2 decimal places
    }
}
