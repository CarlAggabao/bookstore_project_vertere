// ─────────────────────────────────────────
// PAGE LOAD
// ─────────────────────────────────────────
const cartItemMap = {};
document.addEventListener('DOMContentLoaded', function() {
    // Redirect protection
    const token = localStorage.getItem('token');
    if (!token) {
        window.location.href = '/';
        return;
    }
    fetchCart();
});

// ─────────────────────────────────────────
// FETCH CART
// ─────────────────────────────────────────
async function fetchCart() {
    try {
        const response = await fetch('/api/cart', {
            method: 'GET',
            headers: {
                'Authorization': `Bearer ${localStorage.getItem('token')}`
            }
        });

        const data = await response.json();

        if (response.ok) {
            displayCart(data);
        }
    } catch (error) {
        console.error('Unable to connect:', error);
    }
}

// ─────────────────────────────────────────
// DISPLAY CART
// ─────────────────────────────────────────
function displayCart(cart) {
    const tableBody = document.getElementById('cartTableBody');
    const emptyCart = document.getElementById('emptyCart');
    const cartTable = document.getElementById('cartTable');
    const cartSummary = document.getElementById('cartSummary');

    tableBody.innerHTML = '';

    // Show empty message if no items
    if (cart.items.length === 0) {
        emptyCart.style.display = 'block';
        cartTable.style.display = 'none';
        cartSummary.style.display = 'none';
        return;
    }

    // Show table if items exist
    emptyCart.style.display = 'none';
    cartTable.style.display = 'table';
    cartSummary.style.display = 'flex';

    // Populate table rows
    cart.items.forEach(item => {
        cartItemMap[item.cartItemId] = item.bookId;
        const atMaxQty = item.quantity >= item.bookQuantity; // ← check max!
        const row = `
            <tr>
                <td>${item.bookTitle}</td>
                <td>$${item.bookPrice.toFixed(2)}</td>
                <td>
                    <div class="quantity-control">
                        <button class="qty-btn"
                                onclick="adjustQuantity(${item.cartItemId}, 'decrease')">
                            -
                        </button>
                        <span>${item.quantity}</span>
                        <button class="qty-btn"
                                onclick="adjustQuantity(${item.cartItemId}, 'increase')"
                                ${atMaxQty ? 'disabled' : ''}
                                style="${atMaxQty
                                ? 'opacity: 0.5; cursor: not-allowed;'
                                : ''}">
                             +
                        </button>
                    </div>
                </td>
                <td>$${item.totalPrice.toFixed(2)}</td>
                <td>
                    <button 
                        class="remove-btn" 
                        onclick="removeFromCart(${item.cartItemId})">
                        Remove
                    </button>
                </td>
            </tr>
        `;
        tableBody.innerHTML += row;
    });

    // Update grand total
    document.getElementById('grandTotal').textContent =
        cart.grandTotal.toFixed(2);
}

async function adjustQuantity(cartItemId, action) {
    try {
        if (action === 'increase') {
            // Reuse existing addToCart endpoint!
            const bookId = cartItemMap[cartItemId];
            const response = await fetch('/api/cart/add', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${localStorage.getItem('token')}`
                },
                body: JSON.stringify({ bookId: bookId, quantity: 1 })
            });
            const data = await response.json();
            if (response.ok) displayCart(data);

        } else {
            // Decrease → new endpoint
            const response = await fetch(
                `/api/cart/${cartItemId}/decrease`, {
                    method: 'PUT',
                    headers: {
                        'Authorization': `Bearer ${localStorage.getItem('token')}`
                    }
                });
            const data = await response.json();
            if (response.ok) displayCart(data);
        }
    } catch (error) {
        console.error('Unable to connect:', error);
    }
}

// ─────────────────────────────────────────
// REMOVE FROM CART
// ─────────────────────────────────────────
async function removeFromCart(cartItemId) {
    try {
        const response = await fetch(`/api/cart/${cartItemId}`, {
            method: 'DELETE',
            headers: {
                'Authorization': `Bearer ${localStorage.getItem('token')}`
            }
        });

        const data = await response.json();

        if (response.ok) {
            displayCart(data); // refresh cart display
        }
    } catch (error) {
        console.error('Unable to connect:', error);
    }
}

// ─────────────────────────────────────────
// CONFIRM ORDER
// ─────────────────────────────────────────
async function confirmOrder() {
    const btn = document.getElementById('confirmOrderBtn');
    btn.disabled = true;
    btn.textContent = 'Processing...';

    try {
        const response = await fetch('/api/orders', {
            method: 'POST',
            headers: {
                'Authorization': `Bearer ${localStorage.getItem('token')}`
            }
        });

        if (response.ok) {
            // Redirect to orders page after successful order
            window.location.href = 'orders.html';
        } else {
            console.error('Failed to confirm order');
            btn.disabled = false;
            btn.textContent = 'Confirm Order';
        }
    } catch (error) {
        console.error('Unable to connect:', error);
        btn.disabled = false;
        btn.textContent = 'Confirm Order';
    }
}