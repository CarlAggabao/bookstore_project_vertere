// ─────────────────────────────────────────
// PAGE LOAD
// ─────────────────────────────────────────
const bookCache = {};
let allUsers = [];
let allBooks = [];
let allCategories = [];
document.addEventListener('DOMContentLoaded', function() {
    const token = localStorage.getItem('token');
    if (!token) {
        window.location.href = '/';
        return;
    }

    // Load all data on page load
    fetchUsers();
    fetchAllBooks();
    fetchCategories();


    // ← Add search listeners here!
    document.getElementById('userSearch')
        .addEventListener('input', filterUsers);
    document.getElementById('bookSearch')
        .addEventListener('input', filterBooks);
    document.getElementById('categorySearch')
        .addEventListener('input', filterCategories);
});

// ─────────────────────────────────────────
// TAB SWITCHING
// ─────────────────────────────────────────
function switchTab(tab) {
    // Hide all tabs
    document.querySelectorAll('.tab-content')
        .forEach(t => t.style.display = 'none');

    // Remove active from all buttons
    document.querySelectorAll('.tab-btn')
        .forEach(b => b.classList.remove('active'));

    // Show selected tab
    document.getElementById(tab + 'Tab').style.display = 'block';

    // Set active button
    event.target.classList.add('active');
}

// ─────────────────────────────────────────
// USERS
// ─────────────────────────────────────────
async function fetchUsers() {
    showTableSpinner('usersTableBody', 5);
    try {
        const response = await fetch('/api/admin/users', {
            headers: {
                'Authorization': `Bearer ${localStorage.getItem('token')}`
            }
        });
        const data = await response.json();
        if (response.ok) {
            allUsers = data; // ← cache users!
            displayUsers(data);
        }
    } catch (error) {
        console.error('Failed to fetch users:', error);
    }
}

function displayUsers(users) {
    const tbody = document.getElementById('usersTableBody');
    tbody.innerHTML = '';

    if (users.length === 0) {
        tbody.innerHTML = `
            <tr>
                <td colspan="5" class="empty-state">
                    👥 No users found!
                </td>
            </tr>
        `;
        return;
    }

    users.forEach(user => {
        const row = `
            <tr>
                <td>${user.id}</td>
                <td>${user.username}</td>
                <td>
                    <select onchange="updateUserRole(${user.id}, this.value)">
                        <option value="ROLE_USER" 
                            ${user.role === 'ROLE_USER' ? 'selected' : ''}>
                            User
                        </option>
                        <option value="ROLE_ADMIN"
                            ${user.role === 'ROLE_ADMIN' ? 'selected' : ''}>
                            Admin
                        </option>
                    </select>
                </td>
                <td>
                    <span class="status-badge ${user.status.toLowerCase()}">
                        ${user.status}
                    </span>
                </td>
                <td>
                    ${user.role === 'ROLE_ADMIN'
                            ? `<button class="deactivate-btn" disabled 
                               style="opacity: 0.5; cursor: not-allowed;">
                               Deactivate
                           </button>`
                            : user.status === 'ACTIVE'
                                ? `<button class="deactivate-btn" 
                                   onclick="updateUserStatus(${user.id}, 'INACTIVE')">
                                   Deactivate
                               </button>`
                                : `<button class="activate-btn"
                                   onclick="updateUserStatus(${user.id}, 'ACTIVE')">
                                   Activate
                               </button>`
                        }
                </td>
            </tr>
        `;
        tbody.innerHTML += row;
    });
}

async function updateUserRole(id, role) {
    try {
        const response = await fetch(`/api/admin/users/${id}/role`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${localStorage.getItem('token')}`
            },
            body: JSON.stringify({ role: role })
        });
        if (response.ok) {
            showNotification('🔵 User role updated!', 'info');  // ← add this!
            fetchUsers();
        }
    } catch (error) {
        console.error('Failed to update role:', error);
    }
}

async function updateUserStatus(id, status) {
    if (status === 'INACTIVE' &&
        !confirm('Are you sure you want to deactivate this user?')) return;
    try {
        const response = await fetch(`/api/admin/users/${id}/status`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${localStorage.getItem('token')}`
            },
            body: JSON.stringify({ status: status })
        });
        if (response.ok) {
            // Dynamic message based on status!
            showNotification(
                status === 'ACTIVE'
                    ? '✅ User activated!'
                    : '⚠️ User deactivated!',
                status === 'ACTIVE' ? 'success' : 'danger'
            );
            fetchUsers();
        }
    } catch (error) {
        console.error('Failed to update status:', error);
    }
}

// ─────────────────────────────────────────
// BOOKS
// ─────────────────────────────────────────
async function fetchAllBooks() {
    showTableSpinner('booksTableBody', 7);
    try {
        const response = await fetch('/api/admin/books', {
            headers: {
                'Authorization': `Bearer ${localStorage.getItem('token')}`
            }
        });
        const data = await response.json();
        if (response.ok) {
            allBooks = data; // ← cache books!
            displayAdminBooks(data);
        }
    } catch (error) {
        console.error('Failed to fetch books:', error);
    }
}

function displayAdminBooks(books) {
    const tbody = document.getElementById('booksTableBody');
    tbody.innerHTML = '';

    // ← Empty state!
    if (books.length === 0) {
        tbody.innerHTML = `
            <tr>
                <td colspan="7" class="empty-state">
                    📚 No books found!
                </td>
            </tr>
        `;
        return;
    }

    books.forEach(book => {
        bookCache[book.id] = book;

        const row = `
            <tr>
                <td>${book.id}</td>
                <td>${book.title}</td>
                <td>${book.author}</td>
                <td>$${book.price.toFixed(2)}</td>
                <td>${book.quantity}</td>
                <td>
                    <span class="status-badge ${book.status.toLowerCase().replace(/_/g, '-')}">
                        ${book.status.replace(/_/g, ' ')}
                    </span>
                </td>
                <td class="action-buttons">
                    <button class="edit-btn" 
                            onclick="showEditBookForm(${book.id})">
                        Edit
                    </button>
                    ${book.status !== 'INACTIVE'
            ? `<button class="deactivate-btn"
                               onclick="archiveBook(${book.id})">
                               Archive
                           </button>`
            : `<button class="activate-btn"
                               onclick="restoreBook(${book.id})">
                               Restore
                           </button>`
        }
                </td>
            </tr>
        `;
        tbody.innerHTML += row;
    });
}

function showAddBookForm() {
    document.getElementById('bookFormTitle').textContent = 'Add New Book';
    document.getElementById('bookId').value = '';
    document.getElementById('bookTitle').value = '';
    document.getElementById('bookAuthor').value = '';
    document.getElementById('bookPrice').value = '';
    document.getElementById('bookQuantity').value = '';
    document.getElementById('bookDescription').value = '';
    document.getElementById('bookForm').style.display = 'block';
    loadCategoryDropdown();
}

function showEditBookForm(id) {

    const book = bookCache[id];
    document.getElementById('bookFormTitle').textContent = 'Edit Book';
    document.getElementById('bookId').value = book.id;
    document.getElementById('bookTitle').value = book.title;
    document.getElementById('bookAuthor').value = book.author;
    document.getElementById('bookPrice').value = book.price;
    document.getElementById('bookQuantity').value = book.quantity;
    document.getElementById('bookDescription').value = book.description;
    document.getElementById('bookForm').style.display = 'block';
    loadCategoryDropdown(book.category.id);
}

function hideBookForm() {
    document.getElementById('bookForm').style.display = 'none';
}

async function loadCategoryDropdown(selectedId = null) {
    try {
        const response = await fetch('/api/categories', {
            headers: {
                'Authorization': `Bearer ${localStorage.getItem('token')}`
            }
        });
        const categories = await response.json();
        const select = document.getElementById('bookCategory');
        select.innerHTML = '';

        categories.forEach(cat => {
            const option = document.createElement('option');
            option.value = cat.id;
            option.textContent = cat.name;
            if (selectedId && cat.id === selectedId) {
                option.selected = true;
            }
            select.appendChild(option);
        });
    } catch (error) {
        console.error('Failed to load categories:', error);
    }
}

async function saveBook() {
    if (!validateBookForm()) return;

    const id = document.getElementById('bookId').value;
    const bookData = {
        title: document.getElementById('bookTitle').value,
        author: document.getElementById('bookAuthor').value,
        price: parseFloat(document.getElementById('bookPrice').value),
        quantity: parseInt(document.getElementById('bookQuantity').value),
        categoryId: parseInt(document.getElementById('bookCategory').value),
        description: document.getElementById('bookDescription').value
    };

    try {
        // If id exists → update, else → create
        const url = id ? `/api/admin/books/${id}` : '/api/admin/books';
        const method = id ? 'PUT' : 'POST';

        const response = await fetch(url, {
            method: method,
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${localStorage.getItem('token')}`
            },
            body: JSON.stringify(bookData)
        });

        if (response.ok) {
            hideBookForm();
            // Dynamic message based on create or update!
            showNotification(
                id ? '🔵 Book updated!' : '✅ Book added!',
                id ? 'info' : 'success'  // ← second ternary for type!
            );
            fetchAllBooks(); // refresh table
        }
    } catch (error) {
        console.error('Failed to save book:', error);
    }
}

async function archiveBook(id) {
    if (!confirm('Are you sure you want to archive this book?')) return;
    try {
        const response = await fetch(`/api/admin/books/${id}/archive`, {
            method: 'PUT',
            headers: {
                'Authorization': `Bearer ${localStorage.getItem('token')}`
            }
        });
        if (response.ok) {
            showNotification('🔴 Book archived!', 'danger'); // ← add this!
            fetchAllBooks();
        }

    } catch (error) {
        console.error('Failed to archive book:', error);
    }
}

async function restoreBook(id) {
    if (!confirm('Are you sure you want to restore this book?')) return;
    try {
        const response = await fetch(`/api/admin/books/${id}/restore`, {
            method: 'PUT',
            headers: {
                'Authorization': `Bearer ${localStorage.getItem('token')}`
            }
        });
        if (response.ok) {
            showNotification('✅ Book restored!'); // ← add this!
            fetchAllBooks();
        }
    } catch (error) {
        console.error('Failed to restore book:', error);
    }
}

// ─────────────────────────────────────────
// CLIENT SIDE VALIDATION
// ─────────────────────────────────────────
function validateBookForm() {
    const title = document.getElementById('bookTitle').value.trim();
    const author = document.getElementById('bookAuthor').value.trim();
    const price = parseFloat(document.getElementById('bookPrice').value);
    const quantity = parseInt(document.getElementById('bookQuantity').value);
    const description = document.getElementById('bookDescription').value.trim();

    if (!title) {
        alert('Title is required!');
        return false;
    }
    if (!author) {
        alert('Author is required!');
        return false;
    }
    if (!price || price <= 0) {
        alert('Price must be greater than 0!');
        return false;
    }
    if (quantity === undefined || quantity < 0 || isNaN(quantity)) {
        alert('Quantity must be 0 or greater!');
        return false;
    }
    if (!description) {
        alert('Description is required!');
        return false;
    }
    return true;
}

// ─────────────────────────────────────────
// CATEGORIES
// ─────────────────────────────────────────
async function fetchCategories() {
    showTableSpinner('categoriesTableBody', 3);
    try {
        const response = await fetch('/api/admin/categories', {
            headers: {
                'Authorization': `Bearer ${localStorage.getItem('token')}`
            }
        });
        const data = await response.json();
        if (response.ok) {
            allCategories = data; // ← cache categories!
            displayCategories(data);
        }
    } catch (error) {
        console.error('Failed to fetch categories:', error);
    }
}

function displayCategories(categories) {
    const tbody = document.getElementById('categoriesTableBody');
    tbody.innerHTML = '';

    // ← Empty state!
    if (categories.length === 0) {
        tbody.innerHTML = `
            <tr>
                <td colspan="3" class="empty-state">
                    🏷️ No categories found!
                </td>
            </tr>
        `;
        return;
    }

    categories.forEach(category => {
        const row = `
            <tr>
                <td>${category.id}</td>
                <td>${category.name}</td>
                <td class="action-buttons">
                    <button class="edit-btn"
                            onclick="showEditCategoryForm(
                                ${category.id}, '${category.name}')">
                        Edit
                    </button>
                    <button class="deactivate-btn"
                            onclick="deleteCategory(${category.id})">
                        Delete
                    </button>
                </td>
            </tr>
        `;
        tbody.innerHTML += row;
    });
}

function showAddCategoryForm() {
    document.getElementById('categoryFormTitle').textContent =
        'Add New Category';
    document.getElementById('categoryId').value = '';
    document.getElementById('categoryName').value = '';
    document.getElementById('categoryForm').style.display = 'block';
}

function showEditCategoryForm(id, name) {
    document.getElementById('categoryFormTitle').textContent =
        'Edit Category';
    document.getElementById('categoryId').value = id;
    document.getElementById('categoryName').value = name;
    document.getElementById('categoryForm').style.display = 'block';
}

function hideCategoryForm() {
    document.getElementById('categoryForm').style.display = 'none';
}

async function saveCategory() {
    if (!validateCategoryForm()) return;

    const id = document.getElementById('categoryId').value;
    const categoryData = {
        name: document.getElementById('categoryName').value
    };

    try {
        const url = id
            ? `/api/admin/categories/${id}`
            : '/api/admin/categories';
        const method = id ? 'PUT' : 'POST';

        const response = await fetch(url, {
            method: method,
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${localStorage.getItem('token')}`
            },
            body: JSON.stringify(categoryData)
        });

        if (response.ok) {
            hideCategoryForm();
            // Dynamic message based on create or update!
            showNotification(
                id ? '🔵 Book updated!' : '✅ Book added!',
                id ? 'info' : 'success'  // ← second ternary for type!
            );
            fetchCategories();
        }
    } catch (error) {
        console.error('Failed to save category:', error);
    }
}

async function deleteCategory(id) {
    // Confirm before deleting
    if (!confirm('Are you sure you want to delete this category?')) return;

    try {
        const response = await fetch(`/api/admin/categories/${id}`, {
            method: 'DELETE',
            headers: {
                'Authorization': `Bearer ${localStorage.getItem('token')}`
            }
        });

        if (response.ok) {
            showNotification('🔴 Category deleted!', 'danger'); // ← add this!
            fetchCategories();
        } else {
            const error = await response.json();
            showNotification(`⚠️ ${error.message}`, 'error'); // ← error notification!
            alert(error.message);
        }
    } catch (error) {
        console.error('Failed to delete category:', error);
    }
}

// ─────────────────────────────────────────
// CLIENT SIDE VALIDATION
// ─────────────────────────────────────────
function validateCategoryForm() {
    const name = document.getElementById('categoryName').value.trim();

    if (!name) {
        alert('Category name is required!');
        return false;
    }
    return true;
}

// ─────────────────────────────────────────
// CLIENT SIDE FILTERING
// ─────────────────────────────────────────

function filterUsers() {
    const keyword = document.getElementById('userSearch')
        .value.toLowerCase().trim();

    const filtered = allUsers.filter(user =>
        user.username.toLowerCase().includes(keyword)
    );

    displayUsers(filtered);
}

function filterBooks() {
    const keyword = document.getElementById('bookSearch')
        .value.toLowerCase().trim();

    const filtered = allBooks.filter(book =>
        book.title.toLowerCase().includes(keyword) ||
        book.author.toLowerCase().includes(keyword)
    );

    displayAdminBooks(filtered);
}

function filterCategories() {
    const keyword = document.getElementById('categorySearch')
        .value.toLowerCase().trim();

    const filtered = allCategories.filter(category =>
        category.name.toLowerCase().includes(keyword)
    );

    displayCategories(filtered);
}

function showTableSpinner(tbodyId, colspan) {
    const tbody = document.getElementById(tbodyId);
    tbody.innerHTML = `
        <tr>
            <td colspan="${colspan}">
                <div class="spinner-container">
                    <div class="spinner"></div>
                </div>
            </td>
        </tr>
    `;
}

function showNotification(message, type = 'success') {
    const notification = document.getElementById('adminNotification');
    notification.textContent = message;
    notification.className = `notification ${type}`;
    notification.style.display = 'block';
    setTimeout(() => {
        notification.style.display = 'none';
    }, 2000);
}