<?php
require_once __DIR__ . '/config/db.php';
require_once __DIR__ . '/config/audit.php';

ensure_audit_table($conn);

$sql = "SELECT action,
               item_name,
               status,
               quantity,
               performed_by,
               DATE_FORMAT(created_at, '%b %d, %Y %h:%i %p') AS time
        FROM audit_logs
        ORDER BY created_at DESC
        LIMIT 200";

$result = $conn->query($sql);
$data = [];

if ($result) {
    while ($row = $result->fetch_assoc()) {
        $data[] = $row;
    }
}

json_ok(['data' => $data]);
