<?php
require_once __DIR__ . '/config/db.php';

$userId = (int) ($_GET['user_id'] ?? $_POST['user_id'] ?? 0);
if ($userId <= 0) {
    json_err('user_id required');
}

$stmt = $conn->prepare('SELECT id, full_name, username, email, role, profile_photo FROM users WHERE id = ? AND is_active = 1 LIMIT 1');
$stmt->bind_param('i', $userId);
$stmt->execute();
$row = $stmt->get_result()->fetch_assoc();

if (!$row) {
    json_err('User not found');
}

$photo = $row['profile_photo'];
if ($photo && strpos($photo, 'http') !== 0) {
    $row['profile_photo'] = 'http://' . $_SERVER['HTTP_HOST'] . dirname($_SERVER['PHP_SELF']) . '/' . ltrim($photo, '/');
}

json_ok(['data' => $row]);
