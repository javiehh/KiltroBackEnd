package cl.kiltro.productos.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Los tokens se fabrican aquí con la misma clave y los mismos nombres de datos (id, rol, tipo) que usa
 * ms-usuarios: si alguien cambiara esos nombres en un microservicio, estas pruebas lo detectarían.
 */
class JwtServiceTest {

    private static final String SECRETO = "0123456789abcdef0123456789abcdef0123456789abcdef";

    private final JwtService jwt = new JwtService(SECRETO);

    private String token(String secreto, Object id, String rol, String tipo, long minutosDeVida) {
        Date ahora = new Date();
        var builder = Jwts.builder()
                .subject("camila@gmail.com")
                .claim("tipo", tipo)
                .issuedAt(ahora)
                .expiration(new Date(ahora.getTime() + minutosDeVida * 60_000));
        if (id != null) {
            builder.claim("id", id);
        }
        if (rol != null) {
            builder.claim("rol", rol);
        }
        return builder.signWith(Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8)), Jwts.SIG.HS256).compact();
    }

    @Test
    void secretoDemasiadoCorto_impideIniciarElServicio() {
        assertThatThrownBy(() -> new JwtService("corto"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("32");
    }

    @Test
    void accessTokenValido_devuelveIdCorreoYRol() {
        Optional<UsuarioAutenticado> r = jwt.autenticarAcceso(token(SECRETO, 2L, "VENDEDOR", "access", 15));

        assertThat(r).contains(new UsuarioAutenticado(2L, "camila@gmail.com", "VENDEDOR"));
    }

    @Test
    void refreshToken_noAutentica() {
        assertThat(jwt.autenticarAcceso(token(SECRETO, 2L, "VENDEDOR", "refresh", 15))).isEmpty();
    }

    @Test
    void tokenVencido_noAutentica() {
        assertThat(jwt.autenticarAcceso(token(SECRETO, 2L, "VENDEDOR", "access", -1))).isEmpty();
    }

    @Test
    void tokenFirmadoConOtraClave_noAutentica() {
        String otraClave = "zzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzz";

        assertThat(jwt.autenticarAcceso(token(otraClave, 2L, "ADMIN", "access", 15))).isEmpty();
    }

    @Test
    void tokenSinRolOSinId_noAutentica() {
        assertThat(jwt.autenticarAcceso(token(SECRETO, 2L, null, "access", 15))).isEmpty();
        assertThat(jwt.autenticarAcceso(token(SECRETO, null, "ADMIN", "access", 15))).isEmpty();
    }

    @Test
    void textoQueNoEsUnToken_noAutentica() {
        assertThat(jwt.autenticarAcceso("basura")).isEmpty();
        assertThat(jwt.autenticarAcceso("")).isEmpty();
    }

    @Test
    void esPersonal_soloParaAdminYVendedor() {
        assertThat(new UsuarioAutenticado(1L, "a@gmail.com", "ADMIN").esPersonal()).isTrue();
        assertThat(new UsuarioAutenticado(2L, "b@gmail.com", "VENDEDOR").esPersonal()).isTrue();
        assertThat(new UsuarioAutenticado(3L, "c@gmail.com", "CLIENTE").esPersonal()).isFalse();
    }
}
