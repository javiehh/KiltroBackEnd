package cl.kiltro.productos.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;

class JwtAuthFilterTest {

    private static final String SECRETO = "0123456789abcdef0123456789abcdef0123456789abcdef";

    private final JwtAuthFilter filtro = new JwtAuthFilter(new JwtService(SECRETO));

    @AfterEach
    void limpiarContexto() {
        SecurityContextHolder.clearContext();
    }

    private String token(String tipo) {
        Date ahora = new Date();
        return Jwts.builder()
                .subject("pedro@gmail.com")
                .claim("id", 3L)
                .claim("rol", "CLIENTE")
                .claim("tipo", tipo)
                .issuedAt(ahora)
                .expiration(new Date(ahora.getTime() + 15 * 60_000))
                .signWith(Keys.hmacShaKeyFor(SECRETO.getBytes(StandardCharsets.UTF_8)), Jwts.SIG.HS256)
                .compact();
    }

    private Authentication ejecutar(String encabezadoAuthorization) throws ServletException, IOException {
        MockHttpServletRequest request = new MockHttpServletRequest();
        if (encabezadoAuthorization != null) {
            request.addHeader("Authorization", encabezadoAuthorization);
        }
        MockFilterChain cadena = new MockFilterChain();
        filtro.doFilter(request, new MockHttpServletResponse(), cadena);
        assertThat(cadena.getRequest()).isNotNull(); // el filtro nunca corta la petición: siempre continúa
        return SecurityContextHolder.getContext().getAuthentication();
    }

    @Test
    void conAccessTokenValido_registraAlUsuarioConSuRol() throws Exception {
        Authentication auth = ejecutar("Bearer " + token("access"));

        assertThat(auth).isNotNull();
        assertThat(auth.getPrincipal()).isEqualTo(new UsuarioAutenticado(3L, "pedro@gmail.com", "CLIENTE"));
        assertThat(auth.getAuthorities()).hasSize(1);
        assertThat(auth.getAuthorities().iterator().next().getAuthority()).isEqualTo("ROLE_CLIENTE");
    }

    @Test
    void conRefreshToken_quedaAnonimo() throws Exception {
        assertThat(ejecutar("Bearer " + token("refresh"))).isNull();
    }

    @Test
    void sinEncabezado_quedaAnonimo() throws Exception {
        assertThat(ejecutar(null)).isNull();
    }

    @Test
    void conTokenInvalido_quedaAnonimo() throws Exception {
        assertThat(ejecutar("Bearer basura")).isNull();
    }

    @Test
    void conOtroEsquemaDeAutenticacion_quedaAnonimo() throws Exception {
        assertThat(ejecutar("Basic dXN1YXJpbzpjbGF2ZQ==")).isNull();
    }
}
