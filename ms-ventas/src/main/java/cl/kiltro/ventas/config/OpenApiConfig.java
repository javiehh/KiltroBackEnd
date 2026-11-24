package cl.kiltro.ventas.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/**
 * Datos que Swagger muestra en la parte superior de la documentación.
 * Se abre en: http://localhost:8083/swagger-ui.html
 *
 * <p>El botón "Authorize" recibe el accessToken que entrega ms-usuarios en POST /api/v1/auth/login.
 * Sirve el mismo token porque los tres microservicios comparten la clave de firma.</p>
 */
@Configuration
@OpenAPIDefinition(info = @Info(
        title = "Kiltro API - ms-ventas",
        version = "v1",
        description = "Compras de la tienda Kiltro: boletas, historial y reportes de ventas."))
@SecurityScheme(
        name = OpenApiConfig.BEARER,
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "Pega el accessToken que devuelve POST http://localhost:8081/api/v1/auth/login (sin la palabra Bearer)")
public class OpenApiConfig {

    public static final String BEARER = "bearerAuth";
}
