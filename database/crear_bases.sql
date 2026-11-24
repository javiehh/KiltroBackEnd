-- Ejecutar una sola vez en MySQL Workbench (rayo o Ctrl+Shift+Enter).
-- Cada microservicio tiene su propia base de datos; las tablas las crea JPA al iniciar cada uno.
CREATE DATABASE IF NOT EXISTS kiltro_usuarios CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS kiltro_productos CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS kiltro_ventas CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

SHOW DATABASES LIKE 'kiltro_%';
