package cl.kiltro.productos.security;

import cl.kiltro.productos.exception.AccesoDenegadoException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Protege los endpoints internos (descontar y reponer stock).
 *
 * <p>Esos endpoints no los usa ningún navegador: los llama ms-ventas, incluso cuando el comprador no
 * tiene sesión (y por lo tanto no tiene JWT). Por eso se protegen con una clave compartida entre
 * microservicios, que viaja en el encabezado X-Internal-Key y vive en el archivo .env (nunca en GitHub).</p>
 *
 * <p>Si INTERNAL_API_KEY no está definida, la aplicación NO arranca: es mejor fallar al iniciar
 * que dejar los endpoints internos sin protección.</p>
 */
@Component
public class ClaveInterna {

    public static final String ENCABEZADO = "X-Internal-Key";

    private final byte[] clave;

    public ClaveInterna(@Value("${INTERNAL_API_KEY}") String clave) {
        if (clave == null || clave.isBlank()) {
            throw new IllegalStateException("INTERNAL_API_KEY no puede estar vacía");
        }
        this.clave = clave.getBytes(StandardCharsets.UTF_8);
    }

    public void verificar(String recibida) {
        // isEqual compara en tiempo constante: no filtra cuántos caracteres acertó el atacante
        if (recibida == null || !MessageDigest.isEqual(clave, recibida.getBytes(StandardCharsets.UTF_8))) {
            throw new AccesoDenegadoException("Este endpoint es de uso interno entre microservicios");
        }
    }
}
