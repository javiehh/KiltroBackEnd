package cl.kiltro.usuarios.security;

import cl.kiltro.usuarios.model.Rol;
import cl.kiltro.usuarios.model.Usuario;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

class JwtAuthFilterTest {

    private static final String SECRETO = "0123456789abcdef0123456789abcdef0123456789abcdef";

    private final JwtService jwt = new JwtService(SECRETO, 15, 7);
    private final JwtAuthFilter filtro = new JwtAuthFilter(jwt);
    private final Usuario vendedor = Usuario.builder().id(2L).correo("camila@gmail.com").nombre("Camila").rol(Rol.VENDEDOR).build();

    @AfterEach
    void limpiarContexto() {
        SecurityContextHolder.clearContext();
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
        Authentication auth = ejecutar("Bearer " + jwt.generarAccessToken(vendedor));

        assertThat(auth).isNotNull();
        assertThat(auth.getPrincipal()).isEqualTo(new UsuarioAutenticado(2L, "camila@gmail.com", "VENDEDOR"));
        assertThat(auth.getAuthorities()).hasSize(1);
        assertThat(auth.getAuthorities().iterator().next().getAuthority()).isEqualTo("ROLE_VENDEDOR");
    }

    @Test
    void conRefreshToken_quedaAnonimo() throws Exception {
        assertThat(ejecutar("Bearer " + jwt.generarRefreshToken(vendedor))).isNull();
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
