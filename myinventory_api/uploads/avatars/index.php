<?php
header('Content-Type: application/json; charset=utf-8');
echo json_encode([
    'status' => 'success',
    'message' => 'Avatar storage folder. Upload photos from the app profile screen.',
    'note' => 'Open images via http://localhost/myinventory_api/uploads/avatars/user_ID.jpg — not file://'
]);
