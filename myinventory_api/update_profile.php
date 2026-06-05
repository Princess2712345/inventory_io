<?php
require_once __DIR__ . '/config/db.php';
require_once __DIR__ . '/config/audit.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    json_err('POST required', 405);
}

$userId = (int) ($_POST['user_id'] ?? 0);
$fullName = sanitize($conn, $_POST['full_name'] ?? '');
$email = sanitize($conn, $_POST['email'] ?? '');
$username = sanitize($conn, $_POST['username'] ?? '');
$password = $_POST['password'] ?? '';

if ($userId <= 0 || $fullName === '' || $email === '') {
    write_audit_log($conn, 'PROFILE_UPDATE_INVALID_INPUT', 'Profile', 0, 'ADJUST', 'Unknown user');
    json_err('user_id, full_name, and email are required');
}

if ($password !== '') {
    $hash = password_hash($password, PASSWORD_DEFAULT);
    $stmt = $conn->prepare('UPDATE users SET full_name = ?, email = ?, username = ?, password_hash = ? WHERE id = ?');
    $stmt->bind_param('ssssi', $fullName, $email, $username, $hash, $userId);
} else {
    $stmt = $conn->prepare('UPDATE users SET full_name = ?, email = ?, username = ? WHERE id = ?');
    $stmt->bind_param('sssi', $fullName, $email, $username, $userId);
}

if ($stmt->execute()) {
    write_audit_log($conn, 'PROFILE_UPDATE_SUCCESS', 'Profile', 1, 'ADJUST', $fullName);
    json_ok(['message' => 'Profile updated']);
}
write_audit_log($conn, 'PROFILE_UPDATE_FAILED', 'Profile', 0, 'ADJUST', $fullName);
json_err('Could not update profile');
