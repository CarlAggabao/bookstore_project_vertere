// Pagination state
let currentPage = 0;
const pageSize = 5;
let currentKeyword = '';
let currentCategoryId = '';

document.addEventListener('DOMContentLoaded', function() {

    // ─────────────────────────────────────────
    // REDIRECT PROTECTION
    // Check if token exists, if not redirect to login
    // ─────────────────────────────────────────
    const token = localStorage.getItem('token');

    if (!token) {
        window.location.href = '/';
        return; // stop executing the rest of the code
    }

    // ─────────────────────────────────────────
    // If token exists, show the username
    // ─────────────────────────────────────────
    // const username = localStorage.getItem('username');
    // document.getElementById('welcomeMsg').textContent = `Welcome, ${username}!`;

    const username = localStorage.getItem('username');
    const welcomeMsg = document.getElementById('welcomeMsg');
    welcomeMsg.textContent = `Welcome, ${username}!`;

    // ─────────────────────────────────────────
    // Show admin link if user is ROLE_ADMIN ← ADD THIS BLOCK!
    // ─────────────────────────────────────────
    const payload = JSON.parse(atob(token.split('.')[1]));
    if (payload.role === 'ROLE_ADMIN') {
        const adminLink = document.createElement('a');
        adminLink.href = 'admin.html';
        adminLink.className = 'back-link';
        adminLink.textContent = '⚙️ Admin Panel';
        document.querySelector('.navbar-actions').prepend(adminLink);
    }

    fetchBooks();
    loadCategories();

    // Search input debounce
    let debounceTimer;
    document.getElementById('searchInput').addEventListener('input', function() {
        clearTimeout(debounceTimer);
        debounceTimer = setTimeout(() => {
            handleSearch();
        }, 500);
    });

// Category dropdown change
    document.getElementById('categoryFilter').addEventListener('change', function() {
        handleSearch();
    });
});

// async function fetchBooks(){
//     try {
//         const response = await fetch('/api/books', {
//             method: 'GET',
//             headers: { 'Authorization': `Bearer ${localStorage.getItem('token')}`},
//         });
//
//         const data = await response.json();
//
//         if (response.ok) {
//             console.log(data);
//             displayBooks(data);// check the data first!
//         } else {
//             console.error('Failed to fetch books');
//         }
//     } catch (error) {
//         console.error('Unable to connect:', error);
//     }
// }

async function fetchBooks(page = 0) {
    showSpinner();
    try {
        const response = await fetch(
            `/api/books?page=${page}&size=${pageSize}`, {
                method: 'GET',
                headers: {
                    'Authorization': `Bearer ${localStorage.getItem('token')}`
                }
            });

        const data = await response.json();

        if (response.ok) {
            displayBooks(data.content); // ← data.content not data!
            displayPagination(data);    // ← new function!
            currentPage = page;
        }
    } catch (error) {
        console.error('Unable to connect:', error);
    }
}

function displayBooks(books) {
    // 1. Target the tbody element
    const tableBody = document.getElementById('booksTableBody');

    // 2. Clear existing content first
    tableBody.innerHTML = '';

    if (books.length === 0) {
        tableBody.innerHTML = `
            <tr>
                <td colspan="7" class="empty-state">
                    📚 No books found! Try a different search.
                </td>
            </tr>
        `;
        return;
    }

    // 3. Loop through each book and create a row
    books.forEach(book => {
        // 4. Create a row using template literals
        const row = `
            <tr>
                <td>${book.title}</td>
                <td>${book.author}</td>
                <td>$${book.price.toFixed(2)}</td>
                <td>${book.category.name}</td>
                <td>${book.description}</td>
                <td>${book.quantity}</td>
                <td>
                    <span class="status-badge ${book.status.toLowerCase().replace(/_/g, '-')}">
                        ${book.status.replace(/_/g, ' ')}
                    </span>
                </td>
                <td>
                    ${book.status === 'OUT_OF_STOCK'
                            ? `<button class="add-to-cart-btn" disabled
                               style="opacity: 0.5; cursor: not-allowed;">
                               Out of Stock
                           </button>`
                            : `<button class="add-to-cart-btn"
                               onclick="addToCart(${book.id})">
                               Add to Cart
                           </button>`
                        }
                </td>
            </tr>
        `;
        // 5. Append row to tbody
        tableBody.innerHTML += row;
    });
}

async function loadCategories() {
    try {
        const response = await fetch('/api/categories', {
            method: 'GET'
            // no token needed since it's public!
        });

        const categories = await response.json();
        const dropdown = document.getElementById('categoryFilter');

        categories.forEach(category => {
            const option = document.createElement('option');
            option.value = category.id;
            option.textContent = category.name;
            dropdown.appendChild(option);
        });

    } catch (error) {
        console.error('Failed to load categories:', error);
    }
}

// async function handleSearch() {
//     const keyword = document.getElementById('searchInput').value.trim();
//     const categoryId = document.getElementById('categoryFilter').value;
//
//     try {
//         // Build URL with available parameters
//         let url = '/api/books/search?';
//         if (keyword) url += `keyword=${keyword}&`;
//         if (categoryId) url += `categoryId=${categoryId}`;
//
//         const response = await fetch(url, {
//             method: 'GET',
//             headers: {
//                 'Authorization': `Bearer ${localStorage.getItem('token')}`
//             }
//         });
//
//         const data = await response.json();
//
//         if (response.ok) {
//             displayBooks(data);
//         }
//     } catch (error) {
//         console.error('Unable to connect:', error);
//     }
// }

async function handleSearch(page = 0) {
    showSpinner();
    currentKeyword = document.getElementById('searchInput').value.trim();
    currentCategoryId = document.getElementById('categoryFilter').value;

    if (!currentKeyword && !currentCategoryId) {
        fetchBooks(0);
        return;
    }

    try {
        let url = `/api/books/search?page=${page}&size=${pageSize}`;
        if (currentKeyword) url += `&keyword=${currentKeyword}`;
        if (currentCategoryId) url += `&categoryId=${currentCategoryId}`;

        const response = await fetch(url, {
            method: 'GET',
            headers: {
                'Authorization': `Bearer ${localStorage.getItem('token')}`
            }
        });

        const data = await response.json();

        if (response.ok) {
            displayBooks(data.content); // ← data.content!
            displayPagination(data);    // ← new function!
            currentPage = page;
        }
    } catch (error) {
        console.error('Unable to connect:', error);
    }
}

function displayPagination(data) {
    const container = document.getElementById('pagination');
    container.innerHTML = '';

    // Don't show pagination if only one page
    if (data.page.totalPages <= 1) return;

    const isFirst = data.page.number === 0;
    const isLast = data.page.number === data.page.totalPages - 1;

    // Previous button
    const prevBtn = document.createElement('button');
    prevBtn.textContent = '← Prev';
    prevBtn.disabled = isFirst; // disable on first page
    prevBtn.onclick = () => {
        if (currentKeyword || currentCategoryId) {
            handleSearch(currentPage - 1);
        } else {
            fetchBooks(currentPage - 1);
        }
    };
    container.appendChild(prevBtn);

    // Page info
    const pageInfo = document.createElement('span');
    pageInfo.textContent =
        `Page ${data.page.number + 1} of ${data.page.totalPages}`;
    container.appendChild(pageInfo);

    // Next button
    const nextBtn = document.createElement('button');
    nextBtn.textContent = 'Next →';
    nextBtn.disabled = isLast; // disable on last page
    nextBtn.onclick = () => {
        if (currentKeyword || currentCategoryId) {
            handleSearch(currentPage + 1);
        } else {
            fetchBooks(currentPage + 1);
        }
    };
    container.appendChild(nextBtn);
}

function resetBooks() {
    // 1. Clear search input
    document.getElementById('searchInput').value = '';

    // 2. Reset dropdown to "All Categories"
    document.getElementById('categoryFilter').value = '';

    // 3. Reload all books
    currentKeyword = '';
    currentCategoryId = '';
    fetchBooks(0); // ← reset to first page!
}

async function addToCart(bookId) {
    try {
        const response = await fetch('/api/cart/add', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${localStorage.getItem('token')}`
            },
            body: JSON.stringify({
                bookId: bookId,
                quantity: 1  // always add 1 at a time
            })
        });

        if (response.ok) {
            showCartNotification(); // visual feedback!
        } else {
            console.error('Failed to add to cart');
        }
    } catch (error) {
        console.error('Unable to connect:', error);
    }
}

// books.js - update showCartNotification()
function showCartNotification() {
    const notification = document.getElementById('cartNotification');
    notification.className = 'notification success'; // ← add success class!
    notification.style.display = 'block';
    setTimeout(() => {
        notification.style.display = 'none';
    }, 2000);
}

function showSpinner() {
    const tbody = document.getElementById('booksTableBody');
    tbody.innerHTML = `
        <tr>
            <td colspan="7">
                <div class="spinner-container">
                    <div class="spinner"></div>
                </div>
            </td>
        </tr>
    `;
}

function hideSpinner() {
    // displayBooks() will replace spinner automatically!
    const tbody = document.getElementById('booksTableBody');
    tbody.innerHTML = `
        <tr>
            <td colspan="7" style="text-align: center; color: var(--muted);">
                Unable to load books. Please try again.
            </td>
        </tr>
    `;
}