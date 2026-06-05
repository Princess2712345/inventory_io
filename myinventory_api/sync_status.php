<?php
require_once __DIR__ . '/config/db.php';
require_once __DIR__ . '/config/audit.php';

$message = 'Inventory data synchronized with MySQL server';
$conn->query("INSERT INTO sync_log (message) VALUES ('Manual sync from mobile app')");
write_audit_log($conn, 'SYNC_MANUAL', 'Data sync', 1, 'ADJUST', 'System');

$last = $conn->query('SELECT DATE_FORMAT(sync_time, "%b %d, %Y %h:%i %p") AS t FROM sync_log ORDER BY id DESC LIMIT 1');
$row = $last->fetch_assoc();

json_ok([
    'message' => $message,
    'sync_time' => $row['t'] ?? date('M d, Y h:i A')
]);
