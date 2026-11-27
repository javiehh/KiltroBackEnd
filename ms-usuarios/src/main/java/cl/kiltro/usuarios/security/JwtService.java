package cl.kiltro.usuarios.security;

import cl.kiltro.usuarios.model.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Date;
import java.util.Optional;

@Service
public class JwtService {

    public static final String CLAIM_TIPO = "tipo";
    public static final String TIPO_ACCESS = "access";
    public static final String TIPO_REFRESH = "refresh";

    private final SecretKey clave;
    private final long accessMs;
    private final long refreshMs;

    public JwtService(@Value("${jwt.secret}") String secreto,
                      @Value("${jwt.access-minutos}") long accessMinutos,
                      @Value("${jwt.refresh-dias}") long refreshDias) {
        byte[] bytes = secreto.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalStateException("JWT_SECRET debe tener al menos 32 caracteres (256 bits)");
        }
        this.clave = Keys.hmacShaKeyFor(bytes);
        this.accessMs = Duration.ofMinutes(accessMinutos).toMillis();
        this.refreshMs = Duration.ofDays(refreshDias).toMillis();
    }

    public String generarAccessToken(Usuario u) {
        Date ahora = new Date();
        return Jwts.builder()
                .subject(u.getCorreo())
                .claim("id", u.getId())
                .claim("rol", u.getRol().name())
                .claim("nombre", u.getNombre())
                .claim(CLAIM_TIPO, TIPO_ACCESS)
                .issuedAt(ahora)
                .expiration(new Date(ahora.getTime() + accessMs))
                .signWith(clave, Jwts.SIG.HS256)
                .compact();
    }

    public String generarRefreshToken(Usuario u) {
        Date ahora = new Date();
        return Jwts.builder()
                .subject(u.getCorreo())
                .claim("id", u.getId())
                .claim(CLAIM_TIPO, TIPO_REFRESH)
                .issuedAt(ahora)
                .expiration(new Date(ahora.getTime() + refreshMs))
                .signWith(clave, Jwts.SIG.HS256)
                .compact();
    }

    public Claims leer(String token) {
        return Jwts.parser().verifyWith(clave).build().parseSignedClaims(token).getPayload();
    }

    public Optional<UsuarioAutenticado> autenticarAcceso(String token) {
        try {
            Claims claims = leer(token);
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

    public long getAccessSegundos() {
        return accessMs / 1000;
    }
}
