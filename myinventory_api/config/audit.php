<?php

function ensure_audit_table($conn) {
    $sql = "CREATE TABLE IF NOT EXISTS audit_logs (
        id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
        action VARCHAR(80) NOT NULL,
        item_name VARCHAR(150) NOT NULL,
        quantity INT NOT NULL DEFAULT 0,
        status ENUM('IN','OUT','ADJUST') NOT NULL DEFAULT 'ADJUST',
        performed_by VARCHAR(100) NOT NULL DEFAULT 'System',
        created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
    ) ENGINE=InnoDB";
    $conn->query($sql);
}

function write_audit_log($conn, $action, $itemName, $quantity, $status, $performedBy) {
    ensure_audit_table($conn);
    $stmt = $conn->prepare('INSERT INTO audit_logs (action, item_name, quantity, status, performed_by) VALUES (?, ?, ?, ?, ?)');
    if (!$stmt) return false;
    $action = trim((string) $action);
    $itemName = trim((string) $itemName);
    $performedBy = trim((string) $performedBy);
    $quantity = (int) $quantity;
    $status = strtoupper(trim((string) $status));
    if ($status !== 'IN' && $status !== 'OUT' && $status !== 'ADJUST') {
        $status = 'ADJUST';
    }
    if ($action === '') $action = 'GENERIC_EVENT';
    if ($itemName === '') $itemName = 'N/A';
    if ($performedBy === '') $performedBy = 'System';
    $stmt->bind_param('ssiss', $action, $itemName, $quantity, $status, $performedBy);
    return $stmt->execute();
}
