package cl.kiltro.usuarios.exception;

/** El recurso pedido no existe. Se responde como HTTP 404. */
public class RecursoNoEncontradoException extends RuntimeException {
    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
