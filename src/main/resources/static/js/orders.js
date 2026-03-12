// ─────────────────────────────────────────
// PAGE LOAD
// ─────────────────────────────────────────
document.addEventListener('DOMContentLoaded', function() {
    const token = localStorage.getItem('token');
    if (!token) {
        window.location.href = '/';
        return;
    }
    fetchOrders();
});

// ─────────────────────────────────────────
// FETCH ORDERS
// ─────────────────────────────────────────
async function fetchOrders() {
    try {
        const response = await fetch('/api/orders', {
            method: 'GET',
            headers: {
                'Authorization': `Bearer ${localStorage.getItem('token')}`
            }
        });

        const data = await response.json();

        if (response.ok) {
            displayOrders(data);
        }
    } catch (error) {
        console.error('Unable to connect:', error);
    }
}

// ─────────────────────────────────────────
// DISPLAY ORDERS
// ─────────────────────────────────────────
function displayOrders(orders) {
    const ordersList = document.getElementById('ordersList');
    const emptyOrders = document.getElementById('emptyOrders');

    // Show empty message if no orders
    if (orders.length === 0) {
        emptyOrders.style.display = 'block';
        return;
    }

    ordersList.innerHTML = '';

    // Create a card for each order
    orders.forEach(order => {
        // Format date nicely
        const date = new Date(order.orderDate);
        const formattedDate = date.toLocaleDateString('en-US', {
            year: 'numeric',
            month: 'long',
            day: 'numeric',
            hour: '2-digit',
            minute: '2-digit'
        });

        // Build items rows
        const itemRows = order.items.map(item => `
            <tr>
                <td>${item.bookTitle}</td>
                <td>$${item.price.toFixed(2)}</td>
                <td>${item.quantity}</td>
                <td>$${item.totalPrice.toFixed(2)}</td>
            </tr>
        `).join('');

        // Build order card
        const orderCard = `
            <div class="order-card">
                <div class="order-header">
                    <div class="order-info">
                        <span class="order-id">Order Reference #${order.orderId}</span>
                        <span class="order-date">${formattedDate}</span>
                    </div>
                    <span class="order-status ${order.status.toLowerCase()}">
                        ${order.status}
                    </span>
                </div>

                <table class="order-items-table">
                    <thead>
                        <tr>
                            <th>Title</th>
                            <th>Price</th>
                            <th>Quantity</th>
                            <th>Total</th>
                        </tr>
                    </thead>
                    <tbody>
                        ${itemRows}
                    </tbody>
                </table>

                <div class="order-total">
                    Order Total: $${order.totalAmount.toFixed(2)}
                </div>
            </div>
        `;

        ordersList.innerHTML += orderCard;
    });
}