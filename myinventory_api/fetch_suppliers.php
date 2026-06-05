<?php
require_once __DIR__ . '/config/db.php';

$sql = 'SELECT id, supplier_name, contact_name, supplier_contact, phone, email
        FROM suppliers ORDER BY supplier_name ASC';
$result = $conn->query($sql);

$data = [];
while ($row = $result->fetch_assoc()) {
    $data[] = $row;
}

json_ok(['data' => $data]);
