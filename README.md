# Kiltro — Backend (EP3 DSY1104)

Tres microservicios Spring Boot independientes, cada uno con su propia base de datos MySQL.

| Microservicio | Puerto | Base de datos | Responsabilidad |
|---|---|---|---|
| `ms-usuarios` | 8081 | `kiltro_usuarios` | Registro, login, JWT, usuarios y perfil |
| `ms-productos` | 8082 | `kiltro_productos` | Categorías, productos, ofertas, stock |
| `ms-ventas` | 8083 | `kiltro_ventas` | Boletas, historial y reportes |

## Cómo ejecutarlo

1. Enciende MySQL 8 (puerto 3306).
2. Ejecuta `database/crear_bases.sql` en MySQL Workbench.
3. En **cada** carpeta `ms-*`, copia `.env.example` como `.env` y escribe tu contraseña de MySQL.
4. Ejecuta la clase `Ms...Application` de cada microservicio desde el IDE (la carpeta de trabajo debe ser la del microservicio, así encuentra su `.env`).

> Las secciones de endpoints, seguridad JWT, Swagger y pruebas se agregan a medida que se construye cada parte.
