package cl.kiltro.ventas.exception;

/** Se intenta ver algo que pertenece a otra persona. Se responde como HTTP 403. */
public class AccesoDenegadoException extends RuntimeException {
    public AccesoDenegadoException(String mensaje) {
        super(mensaje);
    }
}
