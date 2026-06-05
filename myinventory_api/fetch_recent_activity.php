<?php
require_once __DIR__ . '/config/db.php';

$sql = "SELECT item_name, movement_type AS status, quantity, performed_by,
        DATE_FORMAT(created_at, '%b %d, %Y %h:%i %p') AS time
        FROM stock_movements ORDER BY created_at DESC LIMIT 15";
$result = $conn->query($sql);

$data = [];
while ($row = $result->fetch_assoc()) {
    $data[] = $row;
}

json_ok(['data' => $data]);
