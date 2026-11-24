package cl.kiltro.usuarios.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Encriptador de contraseñas. BCrypt es un hash de un solo sentido con "sal" aleatoria:
 * la misma contraseña genera un hash distinto cada vez y no se puede revertir.
 * Está aparte de SecurityConfig para no tocarlo cuando se reemplace por la seguridad real.
 */
@Configuration
public class PasswordConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
