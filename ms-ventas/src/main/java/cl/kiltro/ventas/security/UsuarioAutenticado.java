package cl.kiltro.ventas.security;

public record UsuarioAutenticado(Long id, String correo, String rol) {

    public boolean esPersonal() {
        return "ADMIN".equals(rol) || "VENDEDOR".equals(rol);
    }
}
