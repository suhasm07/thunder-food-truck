package com.suhas.foodtruck.service;

import com.suhas.foodtruck.model.MenuItem;
import com.suhas.foodtruck.repository.MenuItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MenuService {

    @Autowired
    private MenuItemRepository menuItemRepository;

    /**
     * Get all menu items (including unavailable ones)
     */
    public List<MenuItem> getAllMenuItems() {
        return menuItemRepository.findAll();
    }

    /**
     * Get only available menu items (for customer display)
     */
    public List<MenuItem> getAvailableMenuItems() {
        return menuItemRepository.findByAvailableTrue();
    }

    /**
     * Get a single menu item by ID
     * @throws RuntimeException if item not found
     */
    public MenuItem getMenuItemById(Long id) {
        return menuItemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Menu item not found with id: " + id));
    }

    /**
     * Get menu items by category (only available items)
     */
    public List<MenuItem> getMenuItemsByCategory(String category) {
        return menuItemRepository.findByCategoryAndAvailableTrue(category);
    }

    /**
     * Get all menu items by category (including unavailable)
     */
    public List<MenuItem> getAllItemsByCategory(String category) {
        return menuItemRepository.findByCategory(category);
    }

    /**
     * Search menu items by name
     */
    public List<MenuItem> searchMenuItems(String name) {
        return menuItemRepository.findByNameContainingIgnoreCase(name);
    }

    /**
     * Create a new menu item (for admin)
     */
    public MenuItem createMenuItem(MenuItem menuItem) {
        // Business logic: ensure price is positive
        if(menuItem.getPrice() <= 0) {
            throw new RuntimeException("Price must be greater than 0");
        }
        return menuItemRepository.save(menuItem);
    }

    /**
     * Update an existing menu item (for admin)
     */
    public MenuItem updateMenuItem(Long id, MenuItem updatedItem) {
        MenuItem existingItem = getMenuItemById(id);

        // Update fields
        existingItem.setName(updatedItem.getName());
        existingItem.setDescription(updatedItem.getDescription());
        existingItem.setPrice(updatedItem.getPrice());
        existingItem.setCategory(updatedItem.getCategory());
        existingItem.setAvailable(updatedItem.getAvailable());

        if(updatedItem.getImageUrl() != null) {
            existingItem.setImageUrl(updatedItem.getImageUrl());
        }

        return menuItemRepository.save(existingItem);
    }

    /**
     * Toggle item availability (mark as available/unavailable)
     */
    public MenuItem toggleAvailability(Long id){
        MenuItem item = getMenuItemById(id);
        item.setAvailable(!item.getAvailable());
        return menuItemRepository.save(item);
    }

    /**
     * Delete a menu item (for admin)
     */
    public void deleteMenuItem(Long id) {
        if(!menuItemRepository.existsById(id)) {
            throw new RuntimeException("Menu item not found with id: " + id);
        }
        menuItemRepository.deleteById(id);
    }

    /**
     * Get total count of menu items
     */
    public long getMenuItemCount() {
        return menuItemRepository.count();
    }
}
