package com.suhas.foodtruck.controller;

import com.suhas.foodtruck.model.Order;
import com.suhas.foodtruck.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.coyote.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
@Tag(name = "Orders", description = "Order management APIs for Thunder Food Truck")
public class OrderController {

    @Autowired
    private OrderService orderService;

    /**
     * Create a new order
     * POST /api/orders
     */
    @PostMapping
    @Operation(
            summary = "Create new order",
            description = "Submit a new food order from customer. Order number is auto-generated."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Order created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid order data")
    })
    public ResponseEntity<?> createOrder(@RequestBody Order order) {
        try {
            Order createdOrder = orderService.createOrder(order);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdOrder);
        } catch(RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }



    /**
     * Get all orders (sorted by newest first)
     * GET /api/orders
     */
    @GetMapping
    @Operation(
            summary = "Get all orders",
            description = "Retrieves all orders sorted by creation time (newest first)"
    )
    public ResponseEntity<List<Order>> getAllOrders() {
        List<Order> orders = orderService.getAllOrders();
        return ResponseEntity.ok(orders);
    }

    /**
     * Get pending orders (for kitchen display)
     * GET /api/orders/pending
     */
    @GetMapping("/pending")
    @Operation(
            summary = "Get pending orders",
            description = "Retrieves orders with PENDING or PREPARING status for kitchen display (sorted by oldest first)"
    )
    public ResponseEntity<List<Order>> getPendingOrders() {
        List<Order> orders = orderService.getPendingOrders();
        return ResponseEntity.ok(orders);
    }

    /**
     * Get orders by status
     * GET /api/orders/status/{status}
     */
    @GetMapping("/status/{status}")
    @Operation(
            summary = "Get orders by status",
            description = "Retrieves orders filtered by status (PENDING, PREPARING, READY, COMPLETED)"
    )
    public ResponseEntity<List<Order>> getOrdersByStatus(@PathVariable String status) {
        List<Order> orders = orderService.getOrdersByStatus(status.toUpperCase());
        return ResponseEntity.ok(orders);
    }



    /**
     * Get a single order by ID
     * GET /api/orders/{id}
     */
    @GetMapping("/{id}")
    @Operation(
            summary = "Get order by ID",
            description = "Retrieves a specific order by its ID"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "order found"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    public ResponseEntity<Order> getOrderById(@PathVariable Long id){
        try {
            Order order = orderService.getOrderById(id);
            return ResponseEntity.ok(order);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }



    /**
     * Get order by order number
     * GET /api/orders/number/{orderNumber}
     */
    @GetMapping("/number/{orderNumber}")
    @Operation(
            summary = "Get order by order number",
            description = "Retrieves an order by its order number (e.g., ORD-260125143022)"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order found"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    public ResponseEntity<Order> getOrderByOrderNumber(@PathVariable String orderNumber) {
        try {
            Order order = orderService.getOrderByOrderNumber(orderNumber);
            return ResponseEntity.ok(order);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }



    /**
     * Update order status
     * PATCH /api/orders/{id}/status
     * Body: { "status": "PREPARING" }
     */
    @PatchMapping("/{id}/status")
    @Operation(
            summary = "Update order status",
            description = "Update the status of an order (PENDING → PREPARING → READY → COMPLETED)"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Status updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid status"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    public ResponseEntity<?> updateOrderStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> statusUpdate
    ) {
        try {
            String status = statusUpdate.get("status");
            if(status == null || status.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Status is required"));
            }
            Order updatedOrder = orderService.updateOrderStatus(id, status);
            return ResponseEntity.ok(updatedOrder);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }



    /**
     * Search orders by customer name
     * GET /api/orders/customer?name={name}
     */
    @GetMapping("/customer")
    @Operation(
            summary = "Search orders by customer name",
            description = "Find orders by customer name (case-insensitive, partial match)"
    )
    public ResponseEntity<List<Order>> getOrdersByCustomerName(@RequestParam String name) {
        List<Order> orders = orderService.getOrdersByCustomerName(name);
        return ResponseEntity.ok(orders);
    }



    /**
     * Cancel an order
     * DELETE /api/orders/{id}
     */
    @DeleteMapping("/{id}")
    @Operation(
            summary = "Cancel order",
            description = "Cancel an order (only PENDING orders can be cancelled)"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Order cancelled successfully"),
            @ApiResponse(responseCode = "400", description = "Cannot cancel order in this status"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    public ResponseEntity<?> cancelOrder(@PathVariable Long id) {
        try {
            orderService.cancelOrder(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }



    /**
     * Get order count
     * GET /api/orders/count
     */
    @GetMapping("/count")
    @Operation(
            summary = "Get total order count",
            description = "Get the total number of orders"
    )
    public ResponseEntity<Long> getOrderCount() {
        long count = orderService.getOrderCount();
        return ResponseEntity.ok(count);
    }


    /**
     * Get pending order count
     * GET /api/orders/count/pending
     */
    @GetMapping("/count/pending")
    @Operation(
            summary = "Get pending order count",
            description = "Get the number of orders with PENDING or PREPARING status"
    )
    public ResponseEntity<Long> getPendingOrderCount() {
        long count = orderService.getPendingOrderCount();
        return ResponseEntity.ok(count);
    }
}
