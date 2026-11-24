package cl.kiltro.ventas.exception;

/** Se rompe una regla de negocio (stock insuficiente, boleta anulada...). Se responde como HTTP 409. */
public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
