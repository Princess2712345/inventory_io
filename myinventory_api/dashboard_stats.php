<?php
require_once __DIR__ . '/config/db.php';

$inResult = $conn->query("SELECT COALESCE(SUM(quantity), 0) AS total FROM stock_movements WHERE movement_type = 'IN'");
$outResult = $conn->query("SELECT COALESCE(SUM(quantity), 0) AS total FROM stock_movements WHERE movement_type = 'OUT'");
$itemsResult = $conn->query('SELECT COUNT(*) AS cnt, COALESCE(SUM(quantity), 0) AS units FROM inventory_items');
$lowResult = $conn->query('SELECT COUNT(*) AS cnt FROM inventory_items WHERE quantity > 0 AND quantity <= reorder_level');

$stockIn = (int) $inResult->fetch_assoc()['total'];
$stockOut = (int) $outResult->fetch_assoc()['total'];
$itemsRow = $itemsResult->fetch_assoc();
$lowStock = (int) $lowResult->fetch_assoc()['cnt'];

$total = max(1, $stockIn + $stockOut);

json_ok([
    'stock_in' => $stockIn,
    'stock_out' => $stockOut,
    'total' => $total,
    'item_count' => (int) $itemsRow['cnt'],
    'total_units' => (int) $itemsRow['units'],
    'low_stock_count' => $lowStock
]);
