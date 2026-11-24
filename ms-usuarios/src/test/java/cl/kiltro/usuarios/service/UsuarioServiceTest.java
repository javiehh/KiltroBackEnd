package cl.kiltro.usuarios.service;

import cl.kiltro.usuarios.dto.PerfilRequest;
import cl.kiltro.usuarios.dto.RegistroRequest;
import cl.kiltro.usuarios.dto.UsuarioRequest;
import cl.kiltro.usuarios.dto.UsuarioResponse;
import cl.kiltro.usuarios.exception.DatosInvalidosException;
import cl.kiltro.usuarios.exception.RecursoNoEncontradoException;
import cl.kiltro.usuarios.exception.ReglaNegocioException;
import cl.kiltro.usuarios.model.Rol;
import cl.kiltro.usuarios.model.Usuario;
import cl.kiltro.usuarios.repository.UsuarioRepository;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** El repositorio es simulado, pero el encriptador es el BCrypt real: así se comprueba el hash de verdad. */
@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    UsuarioRepository repo;

    private final PasswordEncoder encoder = new BCryptPasswordEncoder();
    private UsuarioService service;

    @BeforeEach
    void crearService() {
        service = new UsuarioService(repo, encoder);
    }

    private RegistroRequest registro(String run, String correo, String password) {
        return new RegistroRequest(run, "Ana", "Pérez Soto", correo, password,
                "Región Metropolitana de Santiago", "Ñuñoa", "Av. Irarrázaval 1234", null);
    }

    private UsuarioRequest admin(String run, String password) {
        return new UsuarioRequest(run, "Javier", "Herrera", "javier@gmail.com", password, Rol.ADMIN,
                "Región Metropolitana de Santiago", "Ñuñoa", "Av. Siempre Viva 123", null);
    }

    // ------------------------------------------------------------------ registro público

    @Test
    void crearCliente_encriptaLaPasswordYAsignaRolCliente() {
        when(repo.findByRun("218765432")).thenReturn(Optional.empty());
        when(repo.findByCorreoIgnoreCase("ana@gmail.com")).thenReturn(Optional.empty());
        when(repo.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario u = service.crearCliente(registro("218765432", "ana@gmail.com", "ana123"));

        assertThat(u.getRol()).isEqualTo(Rol.CLIENTE);
        assertThat(u.getPassword()).isNotEqualTo("ana123").startsWith("$2"); // hash BCrypt
        assertThat(encoder.matches("ana123", u.getPassword())).isTrue();
        assertThat(u.getRun()).isEqualTo("218765432");
    }

    @Test
    void crearCliente_runConDigitoVerificadorMalo_lanzaDatosInvalidosSinTocarLaBd() {
        assertThatThrownBy(() -> service.crearCliente(registro("218765433", "ana@gmail.com", "ana123")))
                .isInstanceOf(DatosInvalidosException.class)
                .hasMessageContaining("RUN");
        verifyNoInteractions(repo);
    }

    @Test
    void crearCliente_correoDeOtroDominio_lanzaDatosInvalidos() {
        when(repo.findByRun("218765432")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.crearCliente(registro("218765432", "ana@hotmail.com", "ana123")))
                .isInstanceOf(DatosInvalidosException.class)
                .hasMessageContaining("gmail");
        verify(repo, never()).save(any());
    }

    @Test
    void crearCliente_runRepetido_lanzaReglaNegocio() {
        when(repo.findByRun("218765432")).thenReturn(Optional.of(Usuario.builder().id(7L).run("218765432").build()));

        assertThatThrownBy(() -> service.crearCliente(registro("218765432", "ana@gmail.com", "ana123")))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("RUN");
        verify(repo, never()).save(any());
    }

    @Test
    void crearCliente_correoRepetido_lanzaReglaNegocio() {
        when(repo.findByRun("218765432")).thenReturn(Optional.empty());
        when(repo.findByCorreoIgnoreCase("ana@gmail.com"))
                .thenReturn(Optional.of(Usuario.builder().id(8L).correo("ana@gmail.com").build()));

        assertThatThrownBy(() -> service.crearCliente(registro("218765432", "ana@gmail.com", "ana123")))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("correo");
    }

    @Test
    void crearCliente_passwordMuyCorta_lanzaDatosInvalidos() {
        when(repo.findByRun("218765432")).thenReturn(Optional.empty());
        when(repo.findByCorreoIgnoreCase("ana@gmail.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.crearCliente(registro("218765432", "ana@gmail.com", "123")))
                .isInstanceOf(DatosInvalidosException.class)
                .hasMessageContaining("contraseña");
        verify(repo, never()).save(any());
    }

    // ------------------------------------------------------------------ CRUD del admin

    @Test
    void crear_sinPassword_lanzaDatosInvalidos() {
        when(repo.findByRun("111111111")).thenReturn(Optional.empty());
        when(repo.findByCorreoIgnoreCase("javier@gmail.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.crear(admin("111111111", null)))
                .isInstanceOf(DatosInvalidosException.class);
        verify(repo, never()).save(any());
    }

    @Test
    void actualizar_sinPassword_conservaElHashAnterior() {
        Usuario existente = Usuario.builder().id(1L).run("111111111").correo("javier@gmail.com")
                .password("HASH-ANTERIOR").rol(Rol.ADMIN).build();
        when(repo.findById(1L)).thenReturn(Optional.of(existente));
        when(repo.findByRun("111111111")).thenReturn(Optional.of(existente)); // es él mismo
        when(repo.findByCorreoIgnoreCase("javier@gmail.com")).thenReturn(Optional.of(existente));

        UsuarioResponse r = service.actualizar(1L, admin("111111111", null));

        assertThat(existente.getPassword()).isEqualTo("HASH-ANTERIOR");
        assertThat(r.nombre()).isEqualTo("Javier");
    }

    @Test
    void actualizar_conPasswordNueva_laVuelveAEncriptar() {
        Usuario existente = Usuario.builder().id(1L).run("111111111").correo("javier@gmail.com")
                .password("HASH-ANTERIOR").rol(Rol.ADMIN).build();
        when(repo.findById(1L)).thenReturn(Optional.of(existente));
        when(repo.findByRun("111111111")).thenReturn(Optional.of(existente));
        when(repo.findByCorreoIgnoreCase("javier@gmail.com")).thenReturn(Optional.of(existente));

        service.actualizar(1L, admin("111111111", "nueva1"));

        assertThat(existente.getPassword()).isNotEqualTo("HASH-ANTERIOR");
        assertThat(encoder.matches("nueva1", existente.getPassword())).isTrue();
    }

    @Test
    void actualizar_cambiandoElRun_lanzaReglaNegocio() {
        Usuario existente = Usuario.builder().id(1L).run("111111111").build();
        when(repo.findById(1L)).thenReturn(Optional.of(existente));

        assertThatThrownBy(() -> service.actualizar(1L, admin("222222222", null)))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("RUN");
    }

    @Test
    void eliminar_usuarioInexistente_lanzaNoEncontrado() {
        when(repo.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.eliminar(9L, 1L)).isInstanceOf(RecursoNoEncontradoException.class);
        verify(repo, never()).delete(any());
    }

    @Test
    void eliminar_laPropiaCuenta_lanzaReglaNegocioYNoElimina() {
        assertThatThrownBy(() -> service.eliminar(1L, 1L))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("propia cuenta");
        verifyNoInteractions(repo);
    }

    @Test
    void eliminar_otroUsuario_loElimina() {
        Usuario otro = Usuario.builder().id(2L).build();
        when(repo.findById(2L)).thenReturn(Optional.of(otro));

        service.eliminar(2L, 1L);

        verify(repo).delete(otro);
    }

    // ------------------------------------------------------------------ perfil propio

    private PerfilRequest perfil(String correo, String password) {
        return new PerfilRequest("Pedro", "Pérez", correo, password,
                "Región Metropolitana de Santiago", "Ñuñoa", "Nueva dirección 456", null);
    }

    @Test
    void actualizarPerfil_cambiaLosDatosPeroConservaElRunElRolYLaPassword() {
        Usuario pedro = Usuario.builder().id(3L).run("123456785").correo("pedro@gmail.com")
                .password("HASH-ANTERIOR").rol(Rol.CLIENTE).build();
        when(repo.findById(3L)).thenReturn(Optional.of(pedro));
        when(repo.findByRun("123456785")).thenReturn(Optional.of(pedro));
        when(repo.findByCorreoIgnoreCase("pedro@gmail.com")).thenReturn(Optional.of(pedro));

        UsuarioResponse r = service.actualizarPerfil(3L, perfil("pedro@gmail.com", null));

        assertThat(r.direccion()).isEqualTo("Nueva dirección 456");
        assertThat(pedro.getRun()).isEqualTo("123456785");
        assertThat(pedro.getRol()).isEqualTo(Rol.CLIENTE);
        assertThat(pedro.getPassword()).isEqualTo("HASH-ANTERIOR");
    }

    @Test
    void actualizarPerfil_conCorreoDeOtraCuenta_lanzaReglaNegocio() {
        Usuario pedro = Usuario.builder().id(3L).run("123456785").correo("pedro@gmail.com").rol(Rol.CLIENTE).build();
        Usuario camila = Usuario.builder().id(2L).correo("camila@gmail.com").build();
        when(repo.findById(3L)).thenReturn(Optional.of(pedro));
        when(repo.findByRun("123456785")).thenReturn(Optional.of(pedro));
        when(repo.findByCorreoIgnoreCase("camila@gmail.com")).thenReturn(Optional.of(camila));

        assertThatThrownBy(() -> service.actualizarPerfil(3L, perfil("camila@gmail.com", null)))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("correo");
    }

    @Test
    void actualizarPerfil_conPasswordNueva_laVuelveAEncriptar() {
        Usuario pedro = Usuario.builder().id(3L).run("123456785").correo("pedro@gmail.com")
                .password("HASH-ANTERIOR").rol(Rol.CLIENTE).build();
        when(repo.findById(3L)).thenReturn(Optional.of(pedro));
        when(repo.findByRun("123456785")).thenReturn(Optional.of(pedro));
        when(repo.findByCorreoIgnoreCase("pedro@gmail.com")).thenReturn(Optional.of(pedro));

        service.actualizarPerfil(3L, perfil("pedro@gmail.com", "nueva1"));

        assertThat(encoder.matches("nueva1", pedro.getPassword())).isTrue();
    }
}
