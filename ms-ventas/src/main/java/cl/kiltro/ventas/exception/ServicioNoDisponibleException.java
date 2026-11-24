package cl.kiltro.ventas.exception;

/** Otro microservicio (ms-productos) no responde. Se responde como HTTP 503. */
public class ServicioNoDisponibleException extends RuntimeException {
    public ServicioNoDisponibleException(String mensaje) {
        super(mensaje);
    }
}
