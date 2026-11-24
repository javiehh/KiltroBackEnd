package cl.kiltro.usuarios.exception;

/** Un dato no cumple el formato exigido y no se puede expresar con una anotación. Se responde como HTTP 400. */
public class DatosInvalidosException extends RuntimeException {
    public DatosInvalidosException(String mensaje) {
        super(mensaje);
    }
}
