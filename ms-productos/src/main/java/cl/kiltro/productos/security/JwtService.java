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
