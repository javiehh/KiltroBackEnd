package cl.kiltro.productos.security;

/**
 * Quién hace la petición, según su token JWT (el token lo creó ms-usuarios).
 * Se arma solo con los datos del token, sin consultar ninguna base de datos.
 *
 * @param rol nombre del rol: ADMIN, VENDEDOR o CLIENTE
 */
public record UsuarioAutenticado(Long id, String correo, String rol) {

    /** ADMIN y VENDEDOR son el personal de la tienda; CLIENTE es quien compra. */
    public boolean esPersonal() {
        return "ADMIN".equals(rol) || "VENDEDOR".equals(rol);
    }
}
