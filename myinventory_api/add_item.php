<?php
require_once __DIR__ . '/config/db.php';
require_once __DIR__ . '/config/audit.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    json_err('POST required', 405);
}

$itemName = sanitize($conn, $_POST['item_name'] ?? '');
$category = sanitize($conn, $_POST['category'] ?? 'General');
$quantity = (int) ($_POST['quantity'] ?? 0);
$status = strtoupper(sanitize($conn, $_POST['status'] ?? 'IN'));
$sku = sanitize($conn, $_POST['sku'] ?? '');
$unit = sanitize($conn, $_POST['unit'] ?? 'pcs');
$reorderLevel = (int) ($_POST['reorder_level'] ?? 10);

if ($itemName === '' || $quantity <= 0) {
    json_err('Item name and a positive quantity are required');
}

if (!in_array($status, ['IN', 'OUT'], true)) {
    json_err('Status must be IN or OUT');
}

if ($sku === '') {
    $sku = 'SKU-' . strtoupper(substr(md5($itemName . microtime()), 0, 8));
}

$stmt = $conn->prepare('SELECT id, quantity FROM inventory_items WHERE sku = ? OR item_name = ? LIMIT 1');
$stmt->bind_param('ss', $sku, $itemName);
$stmt->execute();
$existing = $stmt->get_result()->fetch_assoc();

$conn->begin_transaction();
try {
    if ($existing) {
        $itemId = (int) $existing['id'];
        $newQty = (int) $existing['quantity'];
        $newQty = $status === 'IN' ? $newQty + $quantity : max(0, $newQty - $quantity);

        $upd = $conn->prepare('UPDATE inventory_items SET quantity = ?, category = ?, unit = ?, reorder_level = ? WHERE id = ?');
        $upd->bind_param('issii', $newQty, $category, $unit, $reorderLevel, $itemId);
        $upd->execute();
    } else {
        if ($status === 'OUT') {
            json_err('Cannot issue stock for an item that does not exist yet');
        }
        $ins = $conn->prepare('INSERT INTO inventory_items (sku, item_name, category, quantity, unit, reorder_level) VALUES (?, ?, ?, ?, ?, ?)');
        $ins->bind_param('sssisi', $sku, $itemName, $category, $quantity, $unit, $reorderLevel);
        $ins->execute();
        $itemId = (int) $conn->insert_id;
    }

    $performedBy = sanitize($conn, $_POST['performed_by'] ?? 'System');
    $log = $conn->prepare('INSERT INTO stock_movements (item_id, item_name, movement_type, quantity, performed_by) VALUES (?, ?, ?, ?, ?)');
    $log->bind_param('issis', $itemId, $itemName, $status, $quantity, $performedBy);
    $log->execute();
    write_audit_log($conn, 'ITEM_STOCK_UPDATE', $itemName, $quantity, $status, $performedBy);

    $conn->commit();
    json_ok(['message' => 'Stock updated successfully', 'sku' => $sku]);
} catch (Exception $e) {
    $conn->rollback();
    json_err('Could not save item: ' . $e->getMessage());
}
