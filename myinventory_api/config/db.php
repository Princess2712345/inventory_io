<?php
header('Content-Type: application/json; charset=utf-8');
header('Access-Control-Allow-Origin: *');

$host = 'localhost';
$db   = 'myinventory_db';
$user = 'root';
$pass = ''; // Set your MySQL password here if root has one in XAMPP

$conn = @new mysqli($host, $user, $pass, $db);
if ($conn->connect_error) {
    http_response_code(500);
    echo json_encode([
        'status' => 'error',
        'message' => 'Database connection failed: ' . $conn->connect_error
            . '. Import database/schema.sql in phpMyAdmin.'
    ]);
    exit;
}
$conn->set_charset('utf8mb4');

function json_ok($data = []) {
    echo json_encode(array_merge(['status' => 'success'], $data));
    exit;
}

function json_err($message, $code = 400) {
    http_response_code($code);
    echo json_encode(['status' => 'error', 'message' => $message]);
    exit;
}

function sanitize($conn, $value) {
    return $conn->real_escape_string(trim($value ?? ''));
}
