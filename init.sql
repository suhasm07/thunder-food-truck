-- ============================================
-- Food Truck Database Schema
-- ============================================

CREATE TABLE IF NOT EXISTS menu_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    price DECIMAL(10, 2) NOT NULL,
    category VARCHAR(50) NOT NULL,
    image_url VARCHAR(255),
    available BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_number VARCHAR(20) NOT NULL UNIQUE,
    customer_name VARCHAR(100) NOT NULL,
    status VARCHAR(20) DEFAULT 'PENDING',
    total_price DECIMAL(10, 2) NOT NULL,
    special_instructions TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    menu_item_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (menu_item_id) REFERENCES menu_items(id)
);

INSERT INTO menu_items (name, description, price, category, available) VALUES
('Paneer Roll', 'Delicious paneer roll with spices', 109.00, 'Rolls - Veg', true),
('Mushroom Roll', 'Fresh mushroom roll with herbs', 109.00, 'Rolls - Veg', true),
('Babycorn Roll', 'Crispy babycorn roll', 109.00, 'Rolls - Veg', true),
('Veg Crispy Roll', 'Crunchy veg crispy roll', 109.00, 'Rolls - Veg', true),
('Thunder Special Veg Roll', 'Special veg roll with Thunder sauce', 129.00, 'Rolls - Veg', true),
('Chicken Masala Roll', 'Spicy chicken masala roll', 129.00, 'Rolls - Non Veg', true),
('Chicken Pepper Roll', 'Pepper-flavored chicken roll', 129.00, 'Rolls - Non Veg', true),
('Chicken Crispy Roll', 'Crispy fried chicken roll', 129.00, 'Rolls - Non Veg', true),
('Thunder Special Chicken Roll', 'Signature Thunder chicken roll', 139.00, 'Rolls - Non Veg', true),
('Thunder Veg Burger', 'Classic veg burger with fresh veggies', 79.00, 'Burger - Veg', true),
('Thunder Double Patty Veg Burger', 'Double veg patty burger', 109.00, 'Burger - Veg', true),
('Thunder Chicken Burger', 'Juicy chicken burger', 89.00, 'Burger - Non Veg', true),
('Thunder Double Chicken Burger', 'Double chicken patty burger', 129.00, 'Burger - Non Veg', true),
('Virgin Mojito', 'Refreshing virgin mojito', 59.00, 'Beverages', true),
('Blue Lagoon', 'Cool blue lagoon drink', 59.00, 'Beverages', true),
('Lichi Mojito', 'Sweet lichi flavored mojito', 59.00, 'Beverages', true),
('Green Apple Mojito', 'Tangy green apple mojito', 59.00, 'Beverages', true),
('Blueberry Mojito', 'Fresh blueberry mojito', 59.00, 'Beverages', true),
('White Sauce Pasta', 'Creamy white sauce pasta', 79.00, 'Pasta', true),
('Chicken White Sauce Pasta', 'Creamy chicken white sauce pasta', 149.00, 'Pasta', true);