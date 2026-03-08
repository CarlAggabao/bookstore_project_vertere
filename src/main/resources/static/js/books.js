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

    fetchBooks();
});

async function fetchBooks(){
    try {
        const response = await fetch('/api/books', {
            method: 'GET',
            headers: { 'Authorization': `Bearer ${localStorage.getItem('token')}`},
        });

        const data = await response.json();

        if (response.ok) {
            console.log(data);
            displayBooks(data);// check the data first!
        } else {
            console.error('Failed to fetch books');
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

    // 3. Loop through each book and create a row
    books.forEach(book => {
        // 4. Create a row using template literals
        const row = `
            <tr>
                <td>${book.title}</td>
                <td>${book.author}</td>
                <td>$${book.price}</td>
                <td>${book.description}</td>
            </tr>
        `;
        // 5. Append row to tbody
        tableBody.innerHTML += row;
    });
}