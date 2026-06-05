<?php
require_once __DIR__ . '/config/db.php';
require_once __DIR__ . '/config/audit.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    json_err('POST required', 405);
}

$userId = (int) ($_POST['user_id'] ?? 0);
$performedBy = sanitize($conn, $_POST['performed_by'] ?? 'System');
if ($userId <= 0) {
    write_audit_log($conn, 'USER_DELETE_INVALID_INPUT', 'User account', 0, 'ADJUST', $performedBy);
    json_err('Invalid user id');
}

$u = $conn->prepare('SELECT full_name FROM users WHERE id = ? LIMIT 1');
$u->bind_param('i', $userId);
$u->execute();
$row = $u->get_result()->fetch_assoc();
$targetName = $row['full_name'] ?? ('User #' . $userId);

$stmt = $conn->prepare('UPDATE users SET is_active = 0 WHERE id = ?');
$stmt->bind_param('i', $userId);
$ok = $stmt->execute();

if ($ok) {
    write_audit_log($conn, 'USER_DELETE_SUCCESS', $targetName, 1, 'OUT', $performedBy);
    json_ok(['message' => 'User removed']);
}

write_audit_log($conn, 'USER_DELETE_FAILED', $targetName, 0, 'ADJUST', $performedBy);
json_err('Could not remove user');
