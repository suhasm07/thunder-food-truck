package com.suhas.foodtruck.controller;

import com.suhas.foodtruck.model.MenuItem;
import com.suhas.foodtruck.service.MenuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/menu")
@CrossOrigin(origins = "*")
@Tag(name = "Menu", description = "Menu management APIs for Thunder Rolls")
public class MenuController {

    @Autowired
    private MenuService menuService;

    /**
     * Get all menu items (including unavailable ones)
     * GET /api/menu
     */
    @GetMapping
    @Operation(summary = "Get all menu items",
            description = "retrieves all menu items including unavailable ones. Use /available endpoint for customer-facing menu."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved menu items"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<MenuItem>> getAllMenuItems() {
        List<MenuItem> items = menuService.getAllMenuItems();
        return ResponseEntity.ok(items);
    }


    /**
     * Get only available menu items (for customer display)
     * GET /api/menu/available
     */
    @GetMapping("/available")
    @Operation(summary = "Get available menu items",
            description = "Retrieves only available menu items for customer ordering interface"
    )
    public ResponseEntity<List<MenuItem>> getAvailableMenuItems() {
        List<MenuItem> items = menuService.getAvailableMenuItems();
        return ResponseEntity.ok(items);
    }


    /**
     * Get a single menu item by ID
     * GET /api/menu/{id}
     */
    @GetMapping("/{id}")
    @Operation(
            summary = "Get menu item by ID",
            description = "Retrieves a specific menu item by its ID"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Menu item found"),
            @ApiResponse(responseCode = "404", description = "Menu item not found")
    })
    public ResponseEntity<MenuItem> getMenuItemById(@PathVariable Long id) {
        try {
            MenuItem item = menuService.getMenuItemById(id);
            return ResponseEntity.ok(item);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Get menu items by category
     * GET /api/menu/category/{category}
     */
    @GetMapping("/category/{category}")
    @Operation(summary = "Get menu items by category",
            description = "Retrieves available menu items filtered by category (e.g., 'Rolls - Veg', 'Burger - Non Veg')"
    )
    public ResponseEntity<List<MenuItem>> getMenuItemsByCategory(@PathVariable String category) {
        List<MenuItem> items = menuService.getMenuItemsByCategory(category);
        return ResponseEntity.ok(items);
    }


    /**
     * Search menu items by name
     * GET /api/menu/search?name={searchTerm}
     */
    @GetMapping("/search")
    @Operation(
            summary = "Search menu items",
            description = "Search menu items by name (case-insensitive, partial match)"
    )
    public ResponseEntity<List<MenuItem>> searchMenuItems(@RequestParam String name) {
        List<MenuItem> items = menuService.searchMenuItems(name);
        return ResponseEntity.ok(items);
    }

    /**
     * Create a new menu item (Admin only)
     * POST /api/menu
     */
    @PostMapping
    @Operation(
            summary = "Create new menu item",
            description = "Add a new item to the menu (Admin feature)"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Menu item created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    public ResponseEntity<MenuItem> createMenuItem(@RequestBody MenuItem menuItem) {
        try {
            MenuItem created = menuService.createMenuItem(menuItem);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }


    /**
     * Update an existing menu item (Admin only)
     * PUT /api/menu/{id}
     */
    @PutMapping("/{id}")
    @Operation(
            summary = "Update menu item",
            description = "Update an existing menu item (Admin feature)"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Menu item updated successfully"),
            @ApiResponse(responseCode = "404", description = "Menu item not found")
    })
    public ResponseEntity<MenuItem> updateMenuItem(
            @PathVariable Long id,
            @RequestBody MenuItem menuItem
    ) {
        try {
            MenuItem updated = menuService.updateMenuItem(id, menuItem);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }



    /**
     * Toggle item availability
     * PATCH /api/menu/{id}/toggle
     */
    @PatchMapping("/{id}/toggle")
    @Operation(
            summary = "Toggle item availability",
            description = "Mark item as available or unavailable"
    )
    public ResponseEntity<MenuItem> toggleAvailability(@PathVariable Long id) {
        try {
            MenuItem updated = menuService.toggleAvailability(id);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }


    /**
     * Delete a menu item (Admin only)
     * DELETE /api/menu/{id}
     */
    @DeleteMapping("/{id}")
    @Operation(
            summary = "Delete menu item",
            description = "Remove a menu item from the system (Admin feature)"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Menu item deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Menu item not found")
    })
    public ResponseEntity<Void> deleteMenuItem(@PathVariable Long id) {
        try {
            menuService.deleteMenuItem(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }


    /**
     * Get menu item count
     * GET /api/menu/count
     */
    @GetMapping("/count")
    @Operation(
            summary = "Get menu item count",
            description = "Get total number of menu items"
    )
    public ResponseEntity<Long> getMenuItemCount() {
        long count = menuService.getMenuItemCount();
        return ResponseEntity.ok(count);
    }
}
