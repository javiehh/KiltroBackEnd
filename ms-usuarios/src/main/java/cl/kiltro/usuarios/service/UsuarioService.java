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
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Reglas de negocio de los usuarios:
 * - RUN válido (módulo 11) y único; no se puede cambiar una vez creado;
 * - correo único y de un dominio permitido;
 * - contraseña de 4 a 10 caracteres, guardada con BCrypt (nunca en texto plano);
 * - al editar, contraseña vacía = no se cambia;
 * - el registro público SIEMPRE crea un CLIENTE;
 * - nadie puede eliminar su propia cuenta ni cambiar su propio rol.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UsuarioService {

    private final UsuarioRepository repo;
    private final PasswordEncoder passwordEncoder;

    public List<UsuarioResponse> listar() {
        return repo.findAllByOrderByIdAsc().stream().map(UsuarioResponse::from).toList();
    }

    public UsuarioResponse obtener(Long id) {
        return UsuarioResponse.from(buscar(id));
    }

    @Transactional
    public UsuarioResponse crear(UsuarioRequest req) {
        Usuario u = new Usuario();
        aplicarDatos(u, req.run(), req.nombre(), req.apellidos(), req.correo(),
                req.region(), req.comuna(), req.direccion(), req.fechaNacimiento());
        u.setRol(req.rol());
        u.setPassword(encriptarObligatoria(req.password()));
        return UsuarioResponse.from(repo.save(u));
    }

    @Transactional
    public UsuarioResponse actualizar(Long id, UsuarioRequest req) {
        Usuario u = buscar(id);
        if (!u.getRun().equals(ValidadorUsuario.normalizarRun(req.run()))) {
            throw new ReglaNegocioException("El RUN no se puede modificar");
        }
        aplicarDatos(u, req.run(), req.nombre(), req.apellidos(), req.correo(),
                req.region(), req.comuna(), req.direccion(), req.fechaNacimiento());
        u.setRol(req.rol());
        if (req.password() != null && !req.password().isBlank()) {
            u.setPassword(encriptarObligatoria(req.password()));
        }
        return UsuarioResponse.from(u); // dentro de @Transactional los cambios se guardan solos
    }

    /** Edición de los datos PROPIOS (pantalla "Mi perfil"): no permite cambiar el RUN ni el rol. */
    @Transactional
    public UsuarioResponse actualizarPerfil(Long id, PerfilRequest req) {
        Usuario u = buscar(id);
        aplicarDatos(u, u.getRun(), req.nombre(), req.apellidos(), req.correo(),
                req.region(), req.comuna(), req.direccion(), req.fechaNacimiento());
        if (req.password() != null && !req.password().isBlank()) {
            u.setPassword(encriptarObligatoria(req.password()));
        }
        return UsuarioResponse.from(u);
    }

    /** idActual es el admin que hace la petición (sale de su token): nadie puede eliminar su propia cuenta. */
    @Transactional
    public void eliminar(Long id, Long idActual) {
        if (id.equals(idActual)) {
            throw new ReglaNegocioException("No puedes eliminar tu propia cuenta");
        }
        repo.delete(buscar(id));
    }

    /** Registro público: el rol SIEMPRE es CLIENTE, sin importar lo que envíe el frontend. */
    @Transactional
    public Usuario crearCliente(RegistroRequest req) {
        Usuario u = new Usuario();
        aplicarDatos(u, req.run(), req.nombre(), req.apellidos(), req.correo(),
                req.region(), req.comuna(), req.direccion(), req.fechaNacimiento());
        u.setRol(Rol.CLIENTE);
        u.setPassword(encriptarObligatoria(req.password()));
        return repo.save(u);
    }

    Usuario buscar(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("El usuario " + id + " no existe"));
    }

    // ------------------------------------------------------------------ reglas

    /** Valida y copia los datos comunes. Sirve para crear (u sin id) y para editar (u existente). */
    private void aplicarDatos(Usuario u, String run, String nombre, String apellidos, String correo,
                              String region, String comuna, String direccion, LocalDate fechaNacimiento) {
        String runNormalizado = ValidadorUsuario.normalizarRun(run);
        if (!ValidadorUsuario.runValido(runNormalizado)) {
            throw new DatosInvalidosException("El RUN no es válido (7 a 9 caracteres sin puntos ni guion, con dígito verificador correcto)");
        }
        repo.findByRun(runNormalizado)
                .filter(otro -> !otro.getId().equals(u.getId()))
                .ifPresent(otro -> {
                    throw new ReglaNegocioException("Ya existe un usuario con el RUN " + runNormalizado);
                });

        String correoNormalizado = correo.trim().toLowerCase();
        if (!ValidadorUsuario.dominioPermitido(correoNormalizado)) {
            throw new DatosInvalidosException("Solo se aceptan correos @gmail.com");
        }
        repo.findByCorreoIgnoreCase(correoNormalizado)
                .filter(otro -> !otro.getId().equals(u.getId()))
                .ifPresent(otro -> {
                    throw new ReglaNegocioException("Ya existe un usuario con el correo " + correoNormalizado);
                });

        u.setRun(runNormalizado);
        u.setCorreo(correoNormalizado);
        u.setNombre(nombre.trim());
        u.setApellidos(apellidos.trim());
        u.setRegion(region.trim());
        u.setComuna(comuna.trim());
        u.setDireccion(direccion.trim());
        u.setFechaNacimiento(fechaNacimiento);
    }

    private String encriptarObligatoria(String password) {
        if (password == null || password.length() < 4 || password.length() > 10) {
            throw new DatosInvalidosException("La contraseña debe tener entre 4 y 10 caracteres");
        }
        return passwordEncoder.encode(password);
    }
}
