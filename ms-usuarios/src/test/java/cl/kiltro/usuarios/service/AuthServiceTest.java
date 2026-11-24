package cl.kiltro.usuarios.service;

import cl.kiltro.usuarios.dto.AuthResponse;
import cl.kiltro.usuarios.dto.LoginRequest;
import cl.kiltro.usuarios.dto.RegistroRequest;
import cl.kiltro.usuarios.exception.NoAutenticadoException;
import cl.kiltro.usuarios.model.Rol;
import cl.kiltro.usuarios.model.Usuario;
import cl.kiltro.usuarios.repository.UsuarioRepository;
import cl.kiltro.usuarios.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** La base de datos está simulada; el BCrypt y los tokens JWT son los reales. */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    private static final String SECRETO = "0123456789abcdef0123456789abcdef0123456789abcdef";

    @Mock
    UsuarioRepository usuarioRepo;
    @Mock
    UsuarioService usuarioService;

    private final PasswordEncoder encoder = new BCryptPasswordEncoder();
    private final JwtService jwt = new JwtService(SECRETO, 15, 7);
    private AuthService service;
    private Usuario javier;

    @BeforeEach
    void preparar() {
        service = new AuthService(usuarioRepo, usuarioService, encoder, jwt);
        javier = Usuario.builder().id(1L).run("111111111").nombre("Javier").apellidos("Herrera")
                .correo("javier@gmail.com").password(encoder.encode("admin1")).rol(Rol.ADMIN).build();
    }

    // ------------------------------------------------------------------ login

    @Test
    void login_conCredencialesCorrectas_entregaAccessYRefreshToken() {
        when(usuarioRepo.findByCorreoIgnoreCase("javier@gmail.com")).thenReturn(Optional.of(javier));

        AuthResponse r = service.login(new LoginRequest("javier@gmail.com", "admin1"));

        assertThat(jwt.autenticarAcceso(r.accessToken())).isPresent();
        assertThat(jwt.leer(r.refreshToken()).get(JwtService.CLAIM_TIPO)).isEqualTo(JwtService.TIPO_REFRESH);
        assertThat(r.expiraEnSegundos()).isEqualTo(900);
        assertThat(r.usuario().rol()).isEqualTo(Rol.ADMIN);
    }

    @Test
    void login_conPasswordIncorrecta_lanzaNoAutenticado() {
        when(usuarioRepo.findByCorreoIgnoreCase("javier@gmail.com")).thenReturn(Optional.of(javier));

        assertThatThrownBy(() -> service.login(new LoginRequest("javier@gmail.com", "otra")))
                .isInstanceOf(NoAutenticadoException.class)
                .hasMessage("Correo o contraseña incorrectos");
    }

    @Test
    void login_conCorreoInexistente_dalElMismoMensajeQueUnaPasswordIncorrecta() {
        when(usuarioRepo.findByCorreoIgnoreCase("nadie@gmail.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.login(new LoginRequest("nadie@gmail.com", "admin1")))
                .isInstanceOf(NoAutenticadoException.class)
                .hasMessage("Correo o contraseña incorrectos"); // no revela si el correo existe
    }

    // ------------------------------------------------------------------ registro

    @Test
    void registro_creaUnClienteEIniciaSuSesion() {
        Usuario cliente = Usuario.builder().id(5L).nombre("Ana").correo("ana@gmail.com").rol(Rol.CLIENTE).password("hash").build();
        when(usuarioService.crearCliente(any(RegistroRequest.class))).thenReturn(cliente);

        AuthResponse r = service.registro(new RegistroRequest("218765432", "Ana", "Pérez Soto", "ana@gmail.com",
                "ana123", "Región Metropolitana de Santiago", "Ñuñoa", "Av. Irarrázaval 1234", null));

        assertThat(r.usuario().rol()).isEqualTo(Rol.CLIENTE);
        assertThat(jwt.autenticarAcceso(r.accessToken())).isPresent();
    }

    // ------------------------------------------------------------------ refresh

    @Test
    void refresh_conRefreshTokenValido_entregaTokensNuevos() {
        when(usuarioRepo.findById(1L)).thenReturn(Optional.of(javier));
        String refresh = jwt.generarRefreshToken(javier);

        AuthResponse r = service.refresh(refresh);

        assertThat(jwt.autenticarAcceso(r.accessToken()))
                .hasValueSatisfying(u -> assertThat(u.rol()).isEqualTo("ADMIN"));
    }

    @Test
    void refresh_conUnAccessToken_loRechaza() {
        // un access token NO sirve para renovar la sesión
        String access = jwt.generarAccessToken(javier);

        assertThatThrownBy(() -> service.refresh(access))
                .isInstanceOf(NoAutenticadoException.class)
                .hasMessageContaining("no es un refresh token");
        verifyNoInteractions(usuarioRepo);
    }

    @Test
    void refresh_conTokenVencido_loRechaza() {
        String vencido = new JwtService(SECRETO, 15, -1).generarRefreshToken(javier);

        assertThatThrownBy(() -> service.refresh(vencido))
                .isInstanceOf(NoAutenticadoException.class)
                .hasMessageContaining("expiró");
    }

    @Test
    void refresh_conTextoQueNoEsUnToken_loRechaza() {
        assertThatThrownBy(() -> service.refresh("basura")).isInstanceOf(NoAutenticadoException.class);
    }

    @Test
    void refresh_siElUsuarioYaFueEliminado_loRechaza() {
        when(usuarioRepo.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.refresh(jwt.generarRefreshToken(javier)))
                .isInstanceOf(NoAutenticadoException.class)
                .hasMessageContaining("ya no existe");
    }
}
