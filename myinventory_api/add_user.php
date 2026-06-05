<?php
require_once __DIR__ . '/config/db.php';
require_once __DIR__ . '/config/audit.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    json_err('POST required', 405);
}

$name = sanitize($conn, $_POST['user_name'] ?? '');
$role = sanitize($conn, $_POST['user_role'] ?? 'Staff');
$performedBy = sanitize($conn, $_POST['performed_by'] ?? 'System');

if ($name === '') {
    write_audit_log($conn, 'USER_ADD_INVALID_INPUT', 'User account', 0, 'ADJUST', $performedBy);
    json_err('Name is required');
}

$username = strtolower(preg_replace('/\s+/', '.', $name)) . rand(100, 999);
$email = $username . '@stockflow.local';
$hash = password_hash('changeme123', PASSWORD_DEFAULT);

$stmt = $conn->prepare('INSERT INTO users (full_name, username, email, password_hash, role) VALUES (?, ?, ?, ?, ?)');
$stmt->bind_param('sssss', $name, $username, $email, $hash, $role);

if ($stmt->execute()) {
    write_audit_log($conn, 'USER_ADD_SUCCESS', $name, 1, 'IN', $performedBy);
    json_ok(['message' => 'User added (temporary password: changeme123)']);
}
write_audit_log($conn, 'USER_ADD_FAILED', $name, 0, 'ADJUST', $performedBy);
json_err('Could not add user');
