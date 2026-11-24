package cl.kiltro.productos.exception;

/** Se rompe una regla de negocio (código repetido, categoría con productos...). Se responde como HTTP 409. */
public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
