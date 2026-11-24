package cl.kiltro.usuarios.exception;

/** Se rompe una regla de negocio (RUN o correo repetido, cambiar el RUN...). Se responde como HTTP 409. */
public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
