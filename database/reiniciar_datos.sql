-- BORRA todos los datos de los tres microservicios y reinicia los contadores de id.
-- Úsalo solo para limpiar pruebas: al reiniciar ms-usuarios y ms-productos se vuelven a cargar los datos iniciales.
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE kiltro_ventas.detalle_boleta;
TRUNCATE TABLE kiltro_ventas.boleta;
TRUNCATE TABLE kiltro_productos.producto;
TRUNCATE TABLE kiltro_productos.categoria;
TRUNCATE TABLE kiltro_usuarios.usuario;
SET FOREIGN_KEY_CHECKS = 1;
