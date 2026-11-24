package cl.kiltro.usuarios.security;

/**
 * Quién hace la petición, según su token. Se arma SOLO con los datos del token (sin consultar la base
 * de datos): por eso un usuario eliminado conserva el acceso hasta que venza su access token (15 min).
 *
 * @param rol nombre del rol: ADMIN, VENDEDOR o CLIENTE
 */
public record UsuarioAutenticado(Long id, String correo, String rol) {
}
