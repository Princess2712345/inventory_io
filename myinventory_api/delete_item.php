<?php
require_once __DIR__ . '/config/db.php';
require_once __DIR__ . '/config/audit.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    json_err('POST required', 405);
}

$itemId = (int) ($_POST['item_id'] ?? 0);
if ($itemId <= 0) {
    write_audit_log($conn, 'ITEM_DELETE_INVALID_INPUT', 'Item', 0, 'ADJUST', 'System');
    json_err('Invalid item id');
}

$performedBy = sanitize($conn, $_POST['performed_by'] ?? 'System');
$itemStmt = $conn->prepare('SELECT item_name, quantity FROM inventory_items WHERE id = ? LIMIT 1');
$itemStmt->bind_param('i', $itemId);
$itemStmt->execute();
$item = $itemStmt->get_result()->fetch_assoc();
if (!$item) {
    write_audit_log($conn, 'ITEM_DELETE_NOT_FOUND', 'Item #' . $itemId, 0, 'ADJUST', $performedBy);
    json_err('Item not found or could not be deleted');
}

$stmt = $conn->prepare('DELETE FROM inventory_items WHERE id = ?');
$stmt->bind_param('i', $itemId);
if ($stmt->execute() && $stmt->affected_rows > 0) {
    write_audit_log($conn, 'ITEM_DELETE', $item['item_name'], (int) $item['quantity'], 'OUT', $performedBy);
    json_ok(['message' => 'Item deleted']);
}
write_audit_log($conn, 'ITEM_DELETE_FAILED', $item['item_name'], (int) $item['quantity'], 'ADJUST', $performedBy);
json_err('Item not found or could not be deleted');
