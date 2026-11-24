package cl.kiltro.productos.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

/**
 * SOLO VALIDA tokens: los crea ms-usuarios. Este microservicio comparte con él la clave jwt.secret,
 * por eso puede comprobar la firma sin llamar a ms-usuarios en cada petición.
 *
 * <p>Los nombres de los datos del token (id, rol, tipo) deben coincidir con los que escribe el
 * JwtService de ms-usuarios.</p>
 */
@Service
public class JwtService {

    public static final String CLAIM_TIPO = "tipo";
    public static final String TIPO_ACCESS = "access";

    private final SecretKey clave;

    public JwtService(@Value("${jwt.secret}") String secreto) {
        byte[] bytes = secreto.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalStateException("JWT_SECRET debe tener al menos 32 caracteres (256 bits)");
        }
        this.clave = Keys.hmacShaKeyFor(bytes);
    }

    /**
     * Devuelve quién es el dueño del token, SOLO si es un access token válido.
     * Un refresh token, un token vencido, alterado o firmado con otra clave dan vacío: la petición queda anónima.
     */
    public Optional<UsuarioAutenticado> autenticarAcceso(String token) {
        try {
            Claims claims = Jwts.parser().verifyWith(clave).build().parseSignedClaims(token).getPayload();
            Object id = claims.get("id");
            String rol = claims.get("rol", String.class);
            if (!TIPO_ACCESS.equals(claims.get(CLAIM_TIPO, String.class)) || !(id instanceof Number) || rol == null) {
                return Optional.empty();
            }
            return Optional.of(new UsuarioAutenticado(((Number) id).longValue(), claims.getSubject(), rol));
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
