// ============================================
// Configuration
// ============================================
const API_URL = 'http://localhost:8080/api';
const REFRESH_INTERVAL = 10000; // 10 seconds in milliseconds

// ============================================
// State Management
// ============================================
let allOrders = [];
let refreshTimer = null;
let countdownTimer = null;
let secondsUntilRefresh = 10;

// ============================================
// Initialization
// ============================================
window.addEventListener('DOMContentLoaded', () => {
    loadOrders();
    startAutoRefresh();
});

// ============================================
// API Functions
// ============================================

/**
 * Fetch pending orders from API
 * Pending = orders with PENDING or PREPARING status
 */
async function loadOrders() {
    try {
        const response = await fetch(`${API_URL}/orders/pending`);

        if (!response.ok) {
            throw new Error('Failed to load orders');
        }

        allOrders = await response.json();
        displayOrders(allOrders);
        updateStatistics(allOrders);

    } catch (error) {
        console.error('Error loading orders:', error);
        showNotification('Failed to load orders', 'error');
    }
}

/**
 * Update order status via API
 */
async function updateOrderStatus(orderId, newStatus) {
    try {
        const response = await fetch(`${API_URL}/orders/${orderId}/status`, {
            method: 'PATCH',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ status: newStatus })
        });

        if (!response.ok) {
            throw new Error('Failed to update order status');
        }

        return await response.json();

    } catch (error) {
        console.error('Error updating order:', error);
        throw error;
    }
}

/**
 * Get total order count for today
 */
async function getTotalOrderCount() {
    try {
        const response = await fetch(`${API_URL}/orders/count`);

        if (!response.ok) {
            return 0;
        }

        return await response.json();

    } catch (error) {
        console.error('Error getting order count:', error);
        return 0;
    }
}

// ============================================
// Display Functions
// ============================================

/**
 * Display orders in grid
 */
function displayOrders(orders) {
    const ordersSection = document.getElementById('orders-section');
    const noOrdersDiv = document.getElementById('no-orders');

    // Show "no orders" message if empty
    if (orders.length === 0) {
        ordersSection.innerHTML = '';
        noOrdersDiv.style.display = 'block';
        return;
    }

    noOrdersDiv.style.display = 'none';
    ordersSection.innerHTML = '';

    // Sort by creation time (oldest first - FIFO)
    orders.sort((a, b) => new Date(a.createdAt) - new Date(b.createdAt));

    orders.forEach(order => {
        const orderCard = createOrderCard(order);
        ordersSection.appendChild(orderCard);
    });
}

/**
 * Create an order card element
 */
function createOrderCard(order) {
    const card = document.createElement('div');
    card.className = `order-card ${order.status.toLowerCase()}`;
    card.setAttribute('data-order-id', order.id);

    // Calculate time elapsed
    const elapsed = getTimeElapsed(order.createdAt);

    // Build order items HTML
    let itemsHTML = '';
    order.orderItems.forEach(item => {
        itemsHTML += `
            <div class="order-item">
                <span class="item-name">${item.menuItem.name}</span>
                <span class="item-qty">×${item.quantity}</span>
            </div>
        `;
    });

    // Build special instructions HTML (if exists)
    let instructionsHTML = '';
    if (order.specialInstructions) {
        instructionsHTML = `
            <div class="special-instructions">
                ${order.specialInstructions}
            </div>
        `;
    }

    // Build action buttons based on current status
    let actionsHTML = '';
    if (order.status === 'PENDING') {
        actionsHTML = `
            <button class="btn btn-start" onclick="changeStatus(${order.id}, 'PREPARING')">
                Start Preparing
            </button>
        `;
    } else if (order.status === 'PREPARING') {
        actionsHTML = `
            <button class="btn btn-ready" onclick="changeStatus(${order.id}, 'READY')">
                Mark as Ready
            </button>
        `;
    }

    // Assemble the card
    card.innerHTML = `
        <div class="order-header">
            <div>
                <div class="order-number">${order.orderNumber}</div>
                <div class="order-time">
                    ${formatTime(order.createdAt)}
                    ${elapsed.badge}
                </div>
            </div>
            <span class="order-status ${order.status.toLowerCase()}">${order.status}</span>
        </div>

        <div class="customer-name">${order.customerName}</div>

        <div class="order-items">
            ${itemsHTML}
        </div>

        ${instructionsHTML}

        <div class="order-total">
            Total: ₹${order.totalPrice.toFixed(2)}
        </div>

        <div class="order-actions">
            ${actionsHTML}
            <button class="btn btn-complete" onclick="changeStatus(${order.id}, 'COMPLETED')">
                Complete
            </button>
        </div>
    `;

    return card;
}

/**
 * Update statistics dashboard
 */
async function updateStatistics(orders) {
    // Count by status
    const pendingCount = orders.filter(o => o.status === 'PENDING').length;
    const preparingCount = orders.filter(o => o.status === 'PREPARING').length;

    // Get total orders
    const totalCount = await getTotalOrderCount();

    // Update UI
    document.getElementById('pending-count').textContent = pendingCount;
    document.getElementById('preparing-count').textContent = preparingCount;
    document.getElementById('total-count').textContent = totalCount;
}

// ============================================
// Order Status Management
// ============================================

/**
 * Change order status
 */
async function changeStatus(orderId, newStatus) {
    try {
        // Disable all buttons for this order
        const card = document.querySelector(`[data-order-id="${orderId}"]`);
        const buttons = card.querySelectorAll('button');
        buttons.forEach(btn => btn.disabled = true);

        // Update status via API
        await updateOrderStatus(orderId, newStatus);

        // Show success notification
        showNotification(`Order updated to ${newStatus}`);

        // If completed, remove from view after brief delay
        if (newStatus === 'COMPLETED') {
            setTimeout(() => {
                card.style.animation = 'slideOut 0.3s ease-out';
                setTimeout(() => {
                    loadOrders(); // Reload to update display
                }, 300);
            }, 1000);
        } else {
            // Reload orders to update display
            loadOrders();
        }

    } catch (error) {
        showNotification('Failed to update order status', 'error');
        // Re-enable buttons
        const card = document.querySelector(`[data-order-id="${orderId}"]`);
        const buttons = card.querySelectorAll('button');
        buttons.forEach(btn => btn.disabled = false);
    }
}

// ============================================
// Auto-Refresh System
// ============================================

/**
 * Start auto-refresh timer
 */
function startAutoRefresh() {
    // Refresh orders every REFRESH_INTERVAL
    refreshTimer = setInterval(() => {
        loadOrders();
        resetCountdown();
    }, REFRESH_INTERVAL);

    // Update countdown display every second
    startCountdown();
}

/**
 * Start countdown display
 */
function startCountdown() {
    secondsUntilRefresh = 10;

    countdownTimer = setInterval(() => {
        secondsUntilRefresh--;
        document.getElementById('refresh-timer').textContent = secondsUntilRefresh;

        if (secondsUntilRefresh <= 0) {
            secondsUntilRefresh = 10;
        }
    }, 1000);
}

/**
 * Reset countdown after manual refresh
 */
function resetCountdown() {
    clearInterval(countdownTimer);
    startCountdown();
}

/**
 * Stop auto-refresh (cleanup)
 */
function stopAutoRefresh() {
    if (refreshTimer) clearInterval(refreshTimer);
    if (countdownTimer) clearInterval(countdownTimer);
}

// Clean up on page unload
window.addEventListener('beforeunload', () => {
    stopAutoRefresh();
});

// ============================================
// Helper Functions
// ============================================

/**
 * Format timestamp to readable time
 */
function formatTime(timestamp) {
    const date = new Date(timestamp);
    const hours = date.getHours().toString().padStart(2, '0');
    const minutes = date.getMinutes().toString().padStart(2, '0');
    const seconds = date.getSeconds().toString().padStart(2, '0');
    return `${hours}:${minutes}:${seconds}`;
}

/**
 * Calculate time elapsed since order was placed
 */
function getTimeElapsed(timestamp) {
    const now = new Date();
    const orderTime = new Date(timestamp);
    const diffMs = now - orderTime;
    const diffMins = Math.floor(diffMs / 60000);

    let badge = '';
    let cssClass = 'new';

    if (diffMins < 5) {
        badge = `<span class="time-elapsed new">${diffMins}m ago</span>`;
    } else if (diffMins < 15) {
        badge = `<span class="time-elapsed warning">${diffMins}m ago</span>`;
    } else {
        badge = `<span class="time-elapsed urgent">${diffMins}m ago ⚠️</span>`;
    }

    return { minutes: diffMins, badge: badge };
}

// ============================================
// Modal Management
// ============================================

/**
 * Show order details in modal (optional feature)
 */
function showOrderDetails(orderId) {
    const order = allOrders.find(o => o.id === orderId);
    if (!order) return;

    const detailsDiv = document.getElementById('order-details');

    let itemsHTML = '';
    order.orderItems.forEach(item => {
        itemsHTML += `
            <div class="order-item">
                <span class="item-name">${item.menuItem.name}</span>
                <span class="item-qty">×${item.quantity}</span>
                <span>₹${(item.price * item.quantity).toFixed(2)}</span>
            </div>
        `;
    });

    detailsDiv.innerHTML = `
        <div class="order-number">${order.orderNumber}</div>
        <div class="customer-name">${order.customerName}</div>
        <div class="order-time">${formatTime(order.createdAt)}</div>
        <div class="order-items">${itemsHTML}</div>
        ${order.specialInstructions ? `<div class="special-instructions">${order.specialInstructions}</div>` : ''}
        <div class="order-total">Total: ₹${order.totalPrice.toFixed(2)}</div>
    `;

    document.getElementById('order-modal').style.display = 'block';
}

/**
 * Close order modal
 */
function closeOrderModal() {
    document.getElementById('order-modal').style.display = 'none';
}

// ============================================
// Notification System
// ============================================

/**
 * Show notification message
 */
function showNotification(message, type = 'success') {
    const notification = document.createElement('div');
    notification.className = `notification ${type}`;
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
    const modal = document.getElementById('order-modal');
    if (event.target === modal) {
        closeOrderModal();
    }
}

// ============================================
// Keyboard Shortcuts (Optional Enhancement)
// ============================================
document.addEventListener('keydown', (e) => {
    // Press 'R' to manually refresh
    if (e.key === 'r' || e.key === 'R') {
        loadOrders();
        resetCountdown();
        showNotification('Refreshed manually');
    }
});