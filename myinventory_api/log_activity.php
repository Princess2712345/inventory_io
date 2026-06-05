<?php
require_once __DIR__ . '/config/db.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    json_err('POST required', 405);
}

$itemName = sanitize($conn, $_POST['item_name'] ?? '');
$quantity = (int) ($_POST['quantity'] ?? 0);
$status = strtoupper(sanitize($conn, $_POST['status'] ?? 'IN'));
$performedBy = sanitize($conn, $_POST['performed_by'] ?? 'System');

if ($itemName === '' || $quantity <= 0) {
    json_err('Invalid activity data');
}

$stmt = $conn->prepare('SELECT id FROM inventory_items WHERE item_name = ? LIMIT 1');
$stmt->bind_param('s', $itemName);
$stmt->execute();
$row = $stmt->get_result()->fetch_assoc();
$itemId = $row ? (int) $row['id'] : 0;

if ($itemId > 0) {
    $log = $conn->prepare('INSERT INTO stock_movements (item_id, item_name, movement_type, quantity, performed_by) VALUES (?, ?, ?, ?, ?)');
    $log->bind_param('issis', $itemId, $itemName, $status, $quantity, $performedBy);
    $log->execute();
}

json_ok(['message' => 'Activity logged']);
