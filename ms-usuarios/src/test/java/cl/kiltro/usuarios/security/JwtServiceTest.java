package cl.kiltro.usuarios.security;

import cl.kiltro.usuarios.model.Rol;
import cl.kiltro.usuarios.model.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Prueba la creación y validación de tokens con una clave de prueba. No necesita Spring ni base de datos. */
class JwtServiceTest {

    private static final String SECRETO = "0123456789abcdef0123456789abcdef0123456789abcdef";

    private final JwtService jwt = new JwtService(SECRETO, 15, 7);
    private final Usuario admin = Usuario.builder().id(1L).correo("javier@gmail.com").nombre("Javier").rol(Rol.ADMIN).build();

    @Test
    void secretoDemasiadoCorto_impideIniciarElServicio() {
        assertThatThrownBy(() -> new JwtService("corto", 15, 7))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("32");
    }

    @Test
    void accessToken_llevaCorreoIdRolYTipoAcceso() {
        Claims claims = jwt.leer(jwt.generarAccessToken(admin));

        assertThat(claims.getSubject()).isEqualTo("javier@gmail.com");
        assertThat(((Number) claims.get("id")).longValue()).isEqualTo(1L);
        assertThat(claims.get("rol", String.class)).isEqualTo("ADMIN");
        assertThat(claims.get("nombre", String.class)).isEqualTo("Javier");
        assertThat(claims.get(JwtService.CLAIM_TIPO, String.class)).isEqualTo(JwtService.TIPO_ACCESS);
    }

    @Test
    void accessToken_vence_a_los15Minutos() {
        Claims claims = jwt.leer(jwt.generarAccessToken(admin));

        long duracionMs = claims.getExpiration().getTime() - claims.getIssuedAt().getTime();
        assertThat(duracionMs).isEqualTo(15 * 60 * 1000L);
        assertThat(jwt.getAccessSegundos()).isEqualTo(900);
    }

    @Test
    void refreshToken_esDeTipoRefreshYNoLlevaRol() {
        Claims claims = jwt.leer(jwt.generarRefreshToken(admin));

        assertThat(claims.get(JwtService.CLAIM_TIPO, String.class)).isEqualTo(JwtService.TIPO_REFRESH);
        assertThat(claims.get("rol")).isNull();
        long duracionMs = claims.getExpiration().getTime() - claims.getIssuedAt().getTime();
        assertThat(duracionMs).isEqualTo(7 * 24 * 60 * 60 * 1000L);
    }

    @Test
    void autenticarAcceso_conAccessTokenValido_devuelveQuienEs() {
        Optional<UsuarioAutenticado> r = jwt.autenticarAcceso(jwt.generarAccessToken(admin));

        assertThat(r).contains(new UsuarioAutenticado(1L, "javier@gmail.com", "ADMIN"));
    }

    @Test
    void autenticarAcceso_conRefreshToken_noAutentica() {
        // un refresh token NO sirve para acceder a los recursos
        assertThat(jwt.autenticarAcceso(jwt.generarRefreshToken(admin))).isEmpty();
    }

    @Test
    void autenticarAcceso_conTokenVencido_noAutentica() {
        JwtService conVencimientoInmediato = new JwtService(SECRETO, -1, 7);
        String vencido = conVencimientoInmediato.generarAccessToken(admin);

        assertThat(jwt.autenticarAcceso(vencido)).isEmpty();
        assertThatThrownBy(() -> jwt.leer(vencido)).isInstanceOf(ExpiredJwtException.class);
    }

    @Test
    void autenticarAcceso_conTokenFirmadoConOtraClave_noAutentica() {
        JwtService otraClave = new JwtService("zzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzz", 15, 7);

        assertThat(jwt.autenticarAcceso(otraClave.generarAccessToken(admin))).isEmpty();
    }

    @Test
    void autenticarAcceso_conFirmaAlterada_noAutentica() {
        String[] partes = jwt.generarAccessToken(admin).split("\\.");
        // se cambia el primer carácter de la firma: ya no coincide con el contenido
        partes[2] = (partes[2].charAt(0) == 'A' ? "B" : "A") + partes[2].substring(1);

        assertThat(jwt.autenticarAcceso(String.join(".", partes))).isEmpty();
    }

    @Test
    void autenticarAcceso_conTextoQueNoEsUnToken_noAutentica() {
        assertThat(jwt.autenticarAcceso("basura")).isEmpty();
        assertThat(jwt.autenticarAcceso("")).isEmpty();
    }
}
