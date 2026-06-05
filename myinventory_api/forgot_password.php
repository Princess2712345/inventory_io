<?php
require_once __DIR__ . '/config/db.php';
require_once __DIR__ . '/config/audit.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    json_err('POST required', 405);
}

$email = sanitize($conn, $_POST['email'] ?? '');
if ($email === '') {
    write_audit_log($conn, 'FORGOT_PASSWORD_INVALID_INPUT', 'Password reset', 0, 'ADJUST', 'Unknown user');
    json_err('Email is required');
}

$stmt = $conn->prepare('SELECT id FROM users WHERE email = ? LIMIT 1');
$stmt->bind_param('s', $email);
$stmt->execute();
$exists = $stmt->get_result()->num_rows > 0;
write_audit_log($conn, 'FORGOT_PASSWORD_REQUEST', 'Password reset', $exists ? 1 : 0, 'ADJUST', $email);

// Do not reveal whether the email exists (security best practice)
json_ok(['message' => $exists
    ? 'If this email is registered, reset instructions have been noted by the administrator.'
    : 'If this email is registered, reset instructions have been noted by the administrator.']);
