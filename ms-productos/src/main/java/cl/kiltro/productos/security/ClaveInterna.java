package cl.kiltro.productos.security;

import cl.kiltro.productos.exception.AccesoDenegadoException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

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
        if (recibida == null || !MessageDigest.isEqual(clave, recibida.getBytes(StandardCharsets.UTF_8))) {
            throw new AccesoDenegadoException("Este endpoint es de uso interno entre microservicios");
        }
    }
}
