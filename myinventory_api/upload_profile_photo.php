<?php
require_once __DIR__ . '/config/db.php';
require_once __DIR__ . '/config/audit.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    json_err('POST required', 405);
}

$userId = 0;
$imageBase64 = '';

$contentType = $_SERVER['CONTENT_TYPE'] ?? $_SERVER['HTTP_CONTENT_TYPE'] ?? '';
if (stripos($contentType, 'application/json') !== false) {
    $raw = file_get_contents('php://input');
    $json = $raw !== false && $raw !== '' ? json_decode($raw, true) : null;
    if (is_array($json)) {
        $userId = (int) ($json['user_id'] ?? 0);
        $imageBase64 = (string) ($json['image_base64'] ?? '');
    }
} else {
    $userId = (int) ($_POST['user_id'] ?? 0);
    $imageBase64 = (string) ($_POST['image_base64'] ?? '');
    // Form encoding turns base64 '+' into spaces
    $imageBase64 = str_replace(' ', '+', $imageBase64);
}

if ($userId <= 0 || $imageBase64 === '') {
    write_audit_log($conn, 'PROFILE_PHOTO_INVALID_INPUT', 'Profile photo', 0, 'ADJUST', 'Unknown user');
    json_err('user_id and image_base64 are required');
}

if (preg_match('/^data:image\/(\w+);base64,/', $imageBase64, $m)) {
    $imageBase64 = substr($imageBase64, strpos($imageBase64, ',') + 1);
}

$data = base64_decode($imageBase64, true);
if ($data === false || strlen($data) < 100) {
    write_audit_log($conn, 'PROFILE_PHOTO_INVALID_DATA', 'Profile photo', 0, 'ADJUST', 'User #' . $userId);
    json_err('Invalid image data');
}

$dir = __DIR__ . '/uploads/avatars';
if (!is_dir($dir)) {
    if (!@mkdir($dir, 0777, true)) {
        write_audit_log($conn, 'PROFILE_PHOTO_FOLDER_CREATE_FAILED', 'Profile photo', 0, 'ADJUST', 'User #' . $userId);
        json_err('Could not create uploads/avatars folder on server');
    }
}

$filename = 'user_' . $userId . '.jpg';
$path = $dir . DIRECTORY_SEPARATOR . $filename;
$written = @file_put_contents($path, $data);
if ($written === false) {
    write_audit_log($conn, 'PROFILE_PHOTO_SAVE_FAILED', 'Profile photo', 0, 'ADJUST', 'User #' . $userId);
    json_err('Could not save image. Run deploy_api_to_xampp.bat and allow write access to uploads/avatars');
}

$relative = 'uploads/avatars/' . $filename;
$stmt = $conn->prepare('UPDATE users SET profile_photo = ? WHERE id = ?');
if (!$stmt) {
    write_audit_log($conn, 'PROFILE_PHOTO_DB_PREPARE_FAILED', 'Profile photo', 0, 'ADJUST', 'User #' . $userId);
    json_err('Database error. Add profile_photo column: run database/migrate_profile.sql in phpMyAdmin');
}
$stmt->bind_param('si', $relative, $userId);
if (!$stmt->execute()) {
    write_audit_log($conn, 'PROFILE_PHOTO_DB_UPDATE_FAILED', 'Profile photo', 0, 'ADJUST', 'User #' . $userId);
    json_err('Could not update profile: ' . $stmt->error);
}

$basePath = rtrim(str_replace('\\', '/', dirname($_SERVER['SCRIPT_NAME'] ?? '')), '/');
$publicUrl = 'http://' . ($_SERVER['HTTP_HOST'] ?? 'localhost') . $basePath . '/' . $relative;
write_audit_log($conn, 'PROFILE_PHOTO_UPLOAD_SUCCESS', 'Profile photo', 1, 'ADJUST', 'User #' . $userId);
json_ok(['message' => 'Photo uploaded', 'profile_photo' => $publicUrl]);
