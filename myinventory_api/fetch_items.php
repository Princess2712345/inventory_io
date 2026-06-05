<?php
require_once __DIR__ . '/config/db.php';

$sql = 'SELECT id, sku, item_name, category, quantity, unit, reorder_level, storage_location
        FROM inventory_items ORDER BY item_name ASC';
$result = $conn->query($sql);

$data = [];
while ($row = $result->fetch_assoc()) {
    $data[] = $row;
}

json_ok(['data' => $data]);
