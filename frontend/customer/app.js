// ============================================
// Configuration
// ============================================
const API_URL = 'http://localhost:8080/api';

// ============================================
// State Management
// ============================================
let allMenuItems = [];
let displayedMenuItems = [];
let cart = [];
let currentCategory = 'all';

// ============================================
// Initialization
// ============================================
window.addEventListener('DOMContentLoaded', () => {
    loadMenu();
});

// ============================================
// API Functions
// ============================================

/**
 * Fetch all available menu items from API
 */
async function loadMenu() {
    try {
        const response = await fetch(`${API_URL}/menu/available`);

        if (!response.ok) {
            throw new Error('Failed to load menu');
        }

        allMenuItems = await response.json();
        displayedMenuItems = allMenuItems;
        displayMenu(allMenuItems);

    } catch (error) {
        console.error('Error loading menu:', error);
        showError('Failed to load menu. Please refresh the page.');
    }
}

/**
 * Submit order to API
 */
async function submitOrder(orderData) {
    try {
        const response = await fetch(`${API_URL}/orders`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(orderData)
        });

        if (!response.ok) {
            throw new Error('Failed to place order');
        }

        return await response.json();

    } catch (error) {
        console.error('Error placing order:', error);
        throw error;
    }
}

// ============================================
// Display Functions
// ============================================

/**
 * Display menu items in grid
 */
function displayMenu(items) {
    const menuSection = document.getElementById('menu-section');

    if (items.length === 0) {
        menuSection.innerHTML = '<div class="loading">No items found in this category.</div>';
        return;
    }

    menuSection.innerHTML = '';

    items.forEach(item => {
        const menuItemDiv = document.createElement('div');
        menuItemDiv.className = 'menu-item';
        menuItemDiv.innerHTML = `
            <div class="menu-item-category">${item.category}</div>
            <h3>${item.name}</h3>
            <p>${item.description || 'Delicious food item'}</p>
            <div class="menu-item-price">₹${item.price.toFixed(2)}</div>
            <button class="add-to-cart-btn" onclick="addToCart(${item.id})">
                Add to Cart
            </button>
        `;
        menuSection.appendChild(menuItemDiv);
    });
}

/**
 * Filter menu by category
 */
function filterByCategory(category) {
    currentCategory = category;

    // Update active button
    document.querySelectorAll('.category-btn').forEach(btn => {
        btn.classList.remove('active');
    });
    event.target.classList.add('active');

    // Filter items
    if (category === 'all') {
        displayedMenuItems = allMenuItems;
    } else {
        displayedMenuItems = allMenuItems.filter(item => item.category === category);
    }

    displayMenu(displayedMenuItems);
}

// ============================================
// Cart Management
// ============================================

/**
 * Add item to cart
 */
function addToCart(itemId) {
    const item = allMenuItems.find(i => i.id === itemId);

    if (!item) {
        showError('Item not found');
        return;
    }

    const existingItem = cart.find(i => i.menuItem.id === itemId);

    if (existingItem) {
        existingItem.quantity++;
    } else {
        cart.push({
            menuItem: item,
            quantity: 1,
            price: item.price
        });
    }

    updateCartCount();
    showNotification(`${item.name} added to cart!`);
}

/**
 * Update cart item quantity
 */
function updateQuantity(index, change) {
    cart[index].quantity += change;

    if (cart[index].quantity <= 0) {
        cart.splice(index, 1);
    }

    if (cart.length === 0) {
        closeCart();
    }

    updateCartCount();
    displayCartItems();
}

/**
 * Update cart count badge
 */
function updateCartCount() {
    const count = cart.reduce((sum, item) => sum + item.quantity, 0);
    document.getElementById('cart-count').textContent = count;
}

/**
 * Display cart items in modal
 */
function displayCartItems() {
    const cartItemsDiv = document.getElementById('cart-items');

    if (cart.length === 0) {
        cartItemsDiv.innerHTML = '<p class="empty-cart">Your cart is empty</p>';
        document.getElementById('cart-total').textContent = '0.00';
        return;
    }

    cartItemsDiv.innerHTML = '';
    let total = 0;

    cart.forEach((item, index) => {
        const itemTotal = item.price * item.quantity;
        total += itemTotal;

        const cartItemDiv = document.createElement('div');
        cartItemDiv.className = 'cart-item';
        cartItemDiv.innerHTML = `
            <div class="cart-item-info">
                <div class="cart-item-name">${item.menuItem.name}</div>
                <div class="cart-item-price">₹${item.price.toFixed(2)} each</div>
            </div>
            <div class="cart-item-controls">
                <button class="qty-btn" onclick="updateQuantity(${index}, -1)">-</button>
                <span class="cart-item-quantity">${item.quantity}</span>
                <button class="qty-btn" onclick="updateQuantity(${index}, 1)">+</button>
                <span class="cart-item-subtotal">₹${itemTotal.toFixed(2)}</span>
            </div>
        `;
        cartItemsDiv.appendChild(cartItemDiv);
    });

    document.getElementById('cart-total').textContent = total.toFixed(2);
}

// ============================================
// Modal Management
// ============================================

/**
 * Show cart modal
 */
function showCart() {
    if (cart.length === 0) {
        showNotification('Your cart is empty!');
        return;
    }

    displayCartItems();
    document.getElementById('cart-modal').style.display = 'block';
}

/**
 * Close cart modal
 */
function closeCart() {
    document.getElementById('cart-modal').style.display = 'none';
}

/**
 * Close confirmation modal
 */
function closeConfirmation() {
    document.getElementById('confirmation-modal').style.display = 'none';
}

// ============================================
// Order Placement
// ============================================

/**
 * Place order
 */
async function placeOrder() {
    const customerName = document.getElementById('customer-name').value.trim();
    const specialInstructions = document.getElementById('special-instructions').value.trim();

    // Validation
    if (!customerName) {
        showNotification('Please enter your name!');
        document.getElementById('customer-name').focus();
        return;
    }

    if (cart.length === 0) {
        showNotification('Your cart is empty!');
        closeCart();
        return;
    }

    // Prepare order data
    const orderData = {
        customerName: customerName,
        specialInstructions: specialInstructions || null,
        orderItems: cart.map(item => ({
            menuItem: { id: item.menuItem.id },
            quantity: item.quantity,
            price: item.price
        })),
        status: 'PENDING'
    };

    try {
        // Show loading state
        const submitButton = event.target;
        submitButton.textContent = 'Placing Order...';
        submitButton.disabled = true;

        // Submit order
        const order = await submitOrder(orderData);

        // Show confirmation
        showConfirmation(order);

        // Clear cart and form
        cart = [];
        updateCartCount();
        document.getElementById('customer-name').value = '';
        document.getElementById('special-instructions').value = '';

        // Close cart modal
        closeCart();

        // Reset button
        submitButton.textContent = 'Place Order';
        submitButton.disabled = false;

    } catch (error) {
        showError('Failed to place order. Please try again.');
        event.target.textContent = 'Place Order';
        event.target.disabled = false;
    }
}

/**
 * Show order confirmation
 */
function showConfirmation(order) {
    document.getElementById('order-number').textContent = order.orderNumber;
    document.getElementById('confirmed-name').textContent = order.customerName;
    document.getElementById('confirmed-total').textContent = order.totalPrice.toFixed(2);
    document.getElementById('confirmation-modal').style.display = 'block';
}

// ============================================
// Notification System
// ============================================

/**
 * Show success notification
 */
function showNotification(message) {
    const notification = document.createElement('div');
    notification.className = 'notification';
    notification.textContent = message;
    document.body.appendChild(notification);

    setTimeout(() => {
        notification.remove();
    }, 3000);
}

/**
 * Show error notification
 */
function showError(message) {
    const notification = document.createElement('div');
    notification.className = 'notification';
    notification.style.background = '#dc3545';
    notification.textContent = message;
    document.body.appendChild(notification);

    setTimeout(() => {
        notification.remove();
    }, 3000);
}

// ============================================
// Close modal when clicking outside
// ============================================
window.onclick = function(event) {
    const cartModal = document.getElementById('cart-modal');
    const confirmModal = document.getElementById('confirmation-modal');

    if (event.target === cartModal) {
        closeCart();
    }
    if (event.target === confirmModal) {
        closeConfirmation();
    }
}