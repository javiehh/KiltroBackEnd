package cl.kiltro.usuarios.exception;

/** Credenciales o token inválidos. Se responde como HTTP 401. */
public class NoAutenticadoException extends RuntimeException {
    public NoAutenticadoException(String mensaje) {
        super(mensaje);
    }
}
