package cl.kiltro.usuarios.dto;

/**
 * Respuesta de login, registro y refresh.
 *
 * @param accessToken      se envía en cada petición: "Authorization: Bearer <accessToken>"
 * @param refreshToken     solo sirve para pedir tokens nuevos en POST /api/v1/auth/refresh
 * @param expiraEnSegundos duración del access token (el frontend lo usa para saber cuándo renovarlo)
 */
public record AuthResponse(String accessToken, String refreshToken, long expiraEnSegundos, UsuarioResponse usuario) {
}
