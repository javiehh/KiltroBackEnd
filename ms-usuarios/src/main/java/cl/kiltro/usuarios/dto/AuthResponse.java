package cl.kiltro.usuarios.dto;

public record AuthResponse(String accessToken, String refreshToken, long expiraEnSegundos, UsuarioResponse usuario) {
}
