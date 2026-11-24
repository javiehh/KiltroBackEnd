package cl.kiltro.productos.exception;

/** Se intenta usar algo para lo que no se tiene permiso. Se responde como HTTP 403. */
public class AccesoDenegadoException extends RuntimeException {
    public AccesoDenegadoException(String mensaje) {
        super(mensaje);
    }
}
