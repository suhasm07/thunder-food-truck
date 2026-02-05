package com.suhas.foodtruck.repository;

import com.suhas.foodtruck.model.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {
    // Custom query methods (Spring Data JPA will implement these automatically!)

    /**
     * Find all available menu items
     * SQL: SELECT * FROM menu_items WHERE available = true
     */
    List<MenuItem> findByAvailableTrue();

    /**
     * Find Menu Items by category
     * SQL: SELECT * FROM menu_items WHERE category = ?
     */
    List<MenuItem> findByCategory(String category);

    /**
     * Find available items in a specific category
     * SQL: SELECT * FROM menu_items WHERE category = ? AND available = true
     */
    List<MenuItem> findByCategoryAndAvailableTrue(String category);

    /**
     * Find menu items by name (case-insensitive, partial match)
     * SQL: SELECT * FROM menu_items WHERE name LIKE %?%
     */
    List<MenuItem> findByNameContainingIgnoreCase(String name);
}
