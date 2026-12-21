<?php
// Router for PHP's built-in server. Does what api/.htaccess does on the hosting: every request under
// /testaurant/api/ goes to api.php (so config.php and db.php are never served as files).
// Everything else is served as a static file from the document root.
$path = parse_url($_SERVER['REQUEST_URI'], PHP_URL_PATH) ?: '/';

if (preg_match('#^/testaurant/api(/|$)#', $path)) {
    require $_SERVER['DOCUMENT_ROOT'] . '/testaurant/api/api.php';
    return true;
}

return false;
