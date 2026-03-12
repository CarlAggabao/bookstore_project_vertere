async function handleLogin() {
    // 1. Get values from input fields
    const username = document.getElementById('username').value.trim();
    const password = document.getElementById('password').value.trim();
    const btn = document.getElementById('loginBtn');
    const messageDiv = document.getElementById('message');

    // 2. Basic frontend validation
    if (!username || !password) {
        showMessage('Please fill in all fields.', 'error');
        return;
    }

    // 3. Disable button while request is in progress
    btn.disabled = true;
    btn.textContent = 'Signing in...';

    try {
        // 4. Make the Fetch API call to your Spring Boot backend
        const response = await fetch('/api/auth/login', {
            method: 'POST',                          // HTTP method
            headers: {
                'Content-Type': 'application/json'   // tells backend to expect JSON
            },
            body: JSON.stringify({                   // converts JS object → JSON string
                username: username,
                password: password
            })
        });

        // 5. Parse the JSON response from backend
        const data = await response.json();

        // 6. Check if request was successful (HTTP 200)
        if (response.ok) {
            // 7. Store token in localStorage for future requests
            localStorage.setItem('token', data.token);
            localStorage.setItem('username', username);

            showMessage('Login successful! Redirecting...', 'success');

            // 8. Redirect to books catalog page after short delay
            setTimeout(() => {
                window.location.href = 'books.html';
            }, 1000);
        } else {
            // 9. Show error message from backend if login failed
            showMessage('Invalid username or password.', 'error');
        }

    } catch (error) {
        // 10. Handle network errors (backend not running, etc.)
        showMessage('Unable to connect. Please try again.', 'error');
    } finally {
        // 11. Re-enable button regardless of success or failure
        btn.disabled = false;
        btn.textContent = 'Sign In';
    }
}


async function handleRegister(){
    const username = document.getElementById('username').value.trim();
    const password = document.getElementById('password').value.trim();
    const confirm_password = document.getElementById('confirm_password').value.trim();
    const btn = document.getElementById('registerBtn');
    const messageDiv = document.getElementById('message');

    if (!username || !password || !confirm_password) {
        showMessage('Please fill in all fields.', 'error');
        return;
    }

    if (password !== confirm_password){
        showMessage('Password does not match.', 'error');
        return;
    }

    btn.disabled = true;
    btn.textContent = 'Registering user...';

    try {
        const response = await fetch('/api/users', {
            method: 'POST',                          // HTTP method
            headers: {
                'Content-Type': 'application/json'   // tells backend to expect JSON
            },
            body: JSON.stringify({                   // converts JS object → JSON string
                username: username,
                password: password
            })
        });

        const data = await response.json();

        if (response.ok) {
            showMessage('Registration successful! Redirecting...', 'success');

            // 8. Redirect to books catalog page after short delay
            setTimeout(() => {
                window.location.href = '/';
            }, 1000);
        } else {
            // 9. Show error message from backend if login failed
            showMessage('Invalid username or password.', 'error');
        }
    } catch (error){
        showMessage('Unable to connect. Please try again.', 'error');
    } finally {
        btn.disabled = false;
        btn.textContent = 'Register';
    }
}

async function handleLogout(){
    localStorage.removeItem('token')
    localStorage.removeItem('username')
    setTimeout(() => {
        window.location.href = '/';
    }, 1000);
}

// Helper function to show messages
function showMessage(text, type) {
    const messageDiv = document.getElementById('message');
    messageDiv.textContent = text;
    messageDiv.className = `message ${type}`;
}

// // Allow pressing Enter key to submit
// document.addEventListener('keypress', function(e) {
//     if (e.key === 'Enter') handleLogin();
// });
//
// // Allow pressing Enter key to submit
// document.addEventListener('keypress', function(e) {
//     if (e.key === 'Enter') handleRegister();
// });

document.addEventListener('keypress', function(e) {
    if (e.key === 'Enter' && document.getElementById('loginBtn')) {
        handleLogin();
    }
});

document.addEventListener('keypress', function(e) {
    if (e.key === 'Enter' && document.getElementById('registerBtn')) {
        handleRegister();
    }
});