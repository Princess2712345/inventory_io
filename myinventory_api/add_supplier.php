<?php
require_once __DIR__ . '/config/db.php';
require_once __DIR__ . '/config/audit.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    json_err('POST required', 405);
}

$name = sanitize($conn, $_POST['supplier_name'] ?? '');
$contact = sanitize($conn, $_POST['supplier_contact'] ?? '');
$phone = sanitize($conn, $_POST['phone'] ?? $contact);
$email = sanitize($conn, $_POST['email'] ?? '');
$performedBy = sanitize($conn, $_POST['performed_by'] ?? 'System');

if ($name === '' || $contact === '') {
    write_audit_log($conn, 'SUPPLIER_ADD_INVALID_INPUT', 'Supplier', 0, 'ADJUST', $performedBy);
    json_err('Company name and contact are required');
}

$stmt = $conn->prepare('INSERT INTO suppliers (supplier_name, supplier_contact, phone, email) VALUES (?, ?, ?, ?)');
$stmt->bind_param('ssss', $name, $contact, $phone, $email);

if ($stmt->execute()) {
    write_audit_log($conn, 'SUPPLIER_ADD_SUCCESS', $name, 1, 'IN', $performedBy);
    json_ok(['message' => 'Supplier registered successfully']);
}
write_audit_log($conn, 'SUPPLIER_ADD_FAILED', $name, 0, 'ADJUST', $performedBy);
json_err('Could not add supplier');
