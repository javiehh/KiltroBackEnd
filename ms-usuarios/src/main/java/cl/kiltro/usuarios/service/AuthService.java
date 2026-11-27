package cl.kiltro.usuarios.service;

import cl.kiltro.usuarios.dto.AuthResponse;
import cl.kiltro.usuarios.dto.LoginRequest;
import cl.kiltro.usuarios.dto.RegistroRequest;
import cl.kiltro.usuarios.dto.UsuarioResponse;
import cl.kiltro.usuarios.exception.NoAutenticadoException;
import cl.kiltro.usuarios.model.Usuario;
import cl.kiltro.usuarios.repository.UsuarioRepository;
import cl.kiltro.usuarios.security.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class AuthService {

    static final String CREDENCIALES_INVALIDAS = "Correo o contraseña incorrectos";

    private final UsuarioRepository usuarioRepo;
    private final UsuarioService usuarioService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final String hashDeRelleno;

    public AuthService(UsuarioRepository usuarioRepo, UsuarioService usuarioService,
                       PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usuarioRepo = usuarioRepo;
        this.usuarioService = usuarioService;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.hashDeRelleno = passwordEncoder.encode("clave-que-nadie-usa");
    }

    public AuthResponse login(LoginRequest req) {
        Optional<Usuario> encontrado = usuarioRepo.findByCorreoIgnoreCase(req.correo().trim());
        boolean coincide = passwordEncoder.matches(req.password(),
                encontrado.map(Usuario::getPassword).orElse(hashDeRelleno));
        if (encontrado.isEmpty() || !coincide) {
            throw new NoAutenticadoException(CREDENCIALES_INVALIDAS);
        }
        return emitirTokens(encontrado.get());
    }

    @Transactional
    public AuthResponse registro(RegistroRequest req) {
        return emitirTokens(usuarioService.crearCliente(req));
    }

    public AuthResponse refresh(String refreshToken) {
        Claims claims;
        try {
            claims = jwtService.leer(refreshToken);
        } catch (JwtException | IllegalArgumentException e) {
            throw new NoAutenticadoException("Tu sesión expiró, vuelve a iniciar sesión");
        }
        if (!JwtService.TIPO_REFRESH.equals(claims.get(JwtService.CLAIM_TIPO, String.class))) {
            throw new NoAutenticadoException("El token enviado no es un refresh token");
        }
        Object id = claims.get("id");
        if (!(id instanceof Number)) {
            throw new NoAutenticadoException("El token enviado no es válido");
        }
        Usuario u = usuarioRepo.findById(((Number) id).longValue())
                .orElseThrow(() -> new NoAutenticadoException("El usuario de la sesión ya no existe"));
        return emitirTokens(u);
    }

    private AuthResponse emitirTokens(Usuario u) {
        return new AuthResponse(
                jwtService.generarAccessToken(u),
                jwtService.generarRefreshToken(u),
                jwtService.getAccessSegundos(),
                UsuarioResponse.from(u));
    }
}
