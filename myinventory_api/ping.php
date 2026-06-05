<?php
header('Content-Type: application/json; charset=utf-8');
echo json_encode([
    'status' => 'success',
    'message' => 'myinventory_api is reachable',
    'time' => date('Y-m-d H:i:s')
]);
