package cl.kiltro.productos.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;

/**
 * Responde los errores de seguridad con el MISMO formato JSON que el resto de la API (ApiError).
 * Estos errores ocurren en el filtro de seguridad, antes de llegar a los controllers, así que
 * @RestControllerAdvice no los alcanza.
 *
 * 401 = no se sabe quién eres (sin token, vencido o inválido). 403 = sabemos quién eres, pero tu rol no alcanza.
 */
@Component
public class ErrorSeguridadHandler implements AuthenticationEntryPoint, AccessDeniedHandler {

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException ex)
            throws IOException {
        escribir(response, 401, "Debes iniciar sesión o tu sesión expiró");
    }

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException ex)
            throws IOException {
        escribir(response, 403, "No tienes permisos para esta acción");
    }

    private static void escribir(HttpServletResponse response, int status, String mensaje) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        // los mensajes son fijos (no incluyen datos del usuario), por eso es seguro armar el JSON a mano
        response.getWriter().write("{\"status\":" + status + ",\"mensaje\":\"" + mensaje
                + "\",\"errores\":null,\"fecha\":\"" + LocalDateTime.now() + "\"}");
    }
}
