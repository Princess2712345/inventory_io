<?php
require_once __DIR__ . '/config/db.php';
require_once __DIR__ . '/config/audit.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    json_err('POST required', 405);
}

$username = sanitize($conn, $_POST['username'] ?? '');
$password = $_POST['password'] ?? '';

if ($username === '' || $password === '') {
    write_audit_log($conn, 'LOGIN_INVALID_INPUT', 'Login', 0, 'ADJUST', $username === '' ? 'Unknown user' : $username);
    json_err('Username and password are required');
}

$stmt = $conn->prepare('SELECT id, full_name, email, password_hash, role FROM users WHERE username = ? AND is_active = 1 LIMIT 1');
$stmt->bind_param('s', $username);
$stmt->execute();
$result = $stmt->get_result();

if ($row = $result->fetch_assoc()) {
    if (password_verify($password, $row['password_hash'])) {
        write_audit_log($conn, 'LOGIN_SUCCESS', 'Login', 0, 'ADJUST', $row['full_name']);
        json_ok([
            'message' => 'Welcome back, ' . $row['full_name'],
            'user_id' => (string) $row['id'],
            'fullname' => $row['full_name'],
            'username' => $username,
            'email' => $row['email'],
            'role' => $row['role']
        ]);
    }
}

write_audit_log($conn, 'LOGIN_FAILED', 'Login', 0, 'ADJUST', $username);
json_err('Invalid username or password');
