package cl.kiltro.productos.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Se ejecuta en cada petición, ANTES de los controladores:
 * 1) lee el encabezado "Authorization: Bearer ...";
 * 2) valida el token (firma, vencimiento y que sea de acceso);
 * 3) si es válido, registra al usuario y su rol en Spring Security.
 *
 * Si no hay token o es inválido, la petición sigue como ANÓNIMA y SecurityConfig decide si la deja
 * pasar (ruta pública) o responde 401. El filtro nunca rechaza por sí mismo.
 */
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private static final String PREFIJO = "Bearer ";

    private final JwtService jwtService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String encabezado = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (encabezado != null && encabezado.startsWith(PREFIJO)) {
            jwtService.autenticarAcceso(encabezado.substring(PREFIJO.length()).trim()).ifPresent(usuario -> {
                // "ROLE_" es el prefijo que Spring exige para que hasRole("ADMIN") funcione
                var autenticacion = new UsernamePasswordAuthenticationToken(
                        usuario, null, List.of(new SimpleGrantedAuthority("ROLE_" + usuario.rol())));
                SecurityContextHolder.getContext().setAuthentication(autenticacion);
            });
        }
        chain.doFilter(request, response);
    }
}
