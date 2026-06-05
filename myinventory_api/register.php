<?php
require_once __DIR__ . '/config/db.php';
require_once __DIR__ . '/config/audit.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    json_err('POST required', 405);
}

$fullName = sanitize($conn, $_POST['full_name'] ?? $_POST['fullname'] ?? '');
$username = sanitize($conn, $_POST['username'] ?? '');
$email = sanitize($conn, $_POST['email'] ?? '');
$password = $_POST['password'] ?? '';
$role = sanitize($conn, $_POST['role'] ?? 'Staff');

if ($fullName === '' || $username === '' || $email === '' || $password === '') {
    write_audit_log($conn, 'REGISTER_INVALID_INPUT', 'Registration', 0, 'ADJUST', $username === '' ? 'Unknown user' : $username);
    json_err('All fields are required');
}

if (!in_array($role, ['Admin', 'Manager', 'Staff'], true)) {
    $role = 'Staff';
}

$hash = password_hash($password, PASSWORD_DEFAULT);
$stmt = $conn->prepare('INSERT INTO users (full_name, username, email, password_hash, role) VALUES (?, ?, ?, ?, ?)');
$stmt->bind_param('sssss', $fullName, $username, $email, $hash, $role);

if ($stmt->execute()) {
    write_audit_log($conn, 'REGISTER_SUCCESS', 'Registration', 1, 'IN', $fullName);
    json_ok([
        'message' => 'Account created successfully',
        'user_id' => (string) $conn->insert_id
    ]);
}

if ($conn->errno === 1062) {
    write_audit_log($conn, 'REGISTER_DUPLICATE', 'Registration', 0, 'ADJUST', $username);
    json_err('Username or email already exists');
}
write_audit_log($conn, 'REGISTER_FAILED', 'Registration', 0, 'ADJUST', $username);
json_err('Registration failed');
