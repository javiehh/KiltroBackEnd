package cl.kiltro.usuarios.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/**
 * Datos que Swagger muestra en la parte superior de la documentación.
 * Se abre en: http://localhost:8081/swagger-ui.html
 *
 * <p>El @SecurityScheme crea el botón "Authorize": se pega el accessToken que devuelve /auth/login
 * y Swagger lo envía como "Authorization: Bearer ..." en las pruebas.</p>
 */
@Configuration
@OpenAPIDefinition(info = @Info(
        title = "Kiltro API - ms-usuarios",
        version = "v1",
        description = "Cuentas de la tienda Kiltro: registro, inicio de sesión (JWT), usuarios y roles (ADMIN, VENDEDOR, CLIENTE)."))
@SecurityScheme(
        name = OpenApiConfig.BEARER,
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "Pega el accessToken que devuelve POST /api/v1/auth/login (sin la palabra Bearer)")
public class OpenApiConfig {

    public static final String BEARER = "bearerAuth";
}
