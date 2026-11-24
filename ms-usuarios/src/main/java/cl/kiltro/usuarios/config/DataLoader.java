package cl.kiltro.usuarios.config;

import cl.kiltro.usuarios.model.Rol;
import cl.kiltro.usuarios.model.Usuario;
import cl.kiltro.usuarios.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Cuentas de demostración, una por rol (las mismas del frontend). Se ejecuta al iniciar y SOLO si la
 * tabla usuario está vacía. Las contraseñas se guardan con BCrypt, nunca en texto plano.
 * Son datos de demostración: en un sistema real se cambian o se eliminan.
 */
@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    private final UsuarioRepository usuarioRepo;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (usuarioRepo.count() > 0) {
            log.info("Datos iniciales omitidos: ya existen usuarios");
            return;
        }

        usuario("111111111", "Javier", "Herrera", "javier@gmail.com", "admin1",
                Rol.ADMIN, "Región Metropolitana de Santiago", "Ñuñoa", "Av. Siempre Viva 123");
        usuario("222222222", "Camila", "Soto", "camila@gmail.com", "vende1",
                Rol.VENDEDOR, "Región de Valparaíso", "Viña del Mar", "Calle Los Álamos 45");
        usuario("123456785", "Pedro", "Pérez", "pedro@gmail.com", "cliente1",
                Rol.CLIENTE, "Región Metropolitana de Santiago", "Ñuñoa", "Los Crisantemos 123");

        log.info("Datos iniciales cargados: {} usuarios", usuarioRepo.count());
    }

    private void usuario(String run, String nombre, String apellidos, String correo, String password,
                         Rol rol, String region, String comuna, String direccion) {
        usuarioRepo.save(Usuario.builder()
                .run(run).nombre(nombre).apellidos(apellidos).correo(correo)
                .password(passwordEncoder.encode(password)).rol(rol)
                .region(region).comuna(comuna).direccion(direccion).build());
    }
}
