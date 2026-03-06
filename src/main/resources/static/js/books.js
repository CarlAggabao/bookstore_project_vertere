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
});