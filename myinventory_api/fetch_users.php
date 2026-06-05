<?php
require_once __DIR__ . '/config/db.php';

$sql = "SELECT id, full_name AS user_name, username, email, role AS user_role FROM users WHERE is_active = 1 ORDER BY full_name ASC";
$result = $conn->query($sql);

$data = [];
while ($row = $result->fetch_assoc()) {
    $data[] = [
        'id' => (string) $row['id'],
        'user_name' => $row['user_name'],
        'username' => $row['username'],
        'email' => $row['email'],
        'user_role' => $row['user_role']
    ];
}

json_ok(['data' => $data]);
