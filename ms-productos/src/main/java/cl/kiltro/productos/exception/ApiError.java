package cl.kiltro.productos.exception;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Formato único de TODOS los errores de la API. El frontend muestra "mensaje";
 * "errores" trae el detalle por campo cuando falla la validación (400).
 */
public record ApiError(int status, String mensaje, Map<String, String> errores, String fecha) {

    public static ApiError de(int status, String mensaje, Map<String, String> errores) {
        return new ApiError(status, mensaje, errores, LocalDateTime.now().toString());
    }
}
