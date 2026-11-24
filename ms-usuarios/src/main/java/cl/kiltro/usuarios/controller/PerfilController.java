package cl.kiltro.usuarios.controller;

import cl.kiltro.usuarios.config.OpenApiConfig;
import cl.kiltro.usuarios.dto.PerfilRequest;
import cl.kiltro.usuarios.dto.UsuarioResponse;
import cl.kiltro.usuarios.security.UsuarioAutenticado;
import cl.kiltro.usuarios.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Datos propios del usuario con sesión (cualquier rol). El id sale del TOKEN, nunca de la URL ni del cuerpo:
 * así nadie puede editar el perfil de otra persona.
 */
@RestController
@RequestMapping("/api/v1/perfil")
@RequiredArgsConstructor
@SecurityRequirement(name = OpenApiConfig.BEARER)
@Tag(name = "Perfil", description = "Datos del usuario con sesión")
public class PerfilController {

    private final UsuarioService service;

    @GetMapping
    @Operation(summary = "Ver mi perfil (con sesión)")
    public UsuarioResponse ver(@Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado actual) {
        return service.obtener(actual.id());
    }

    @PutMapping
    @Operation(summary = "Editar mi perfil (con sesión)",
            description = "No permite cambiar el RUN ni el rol. Si la contraseña no se envía o va vacía, se conserva la actual")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    @ApiResponse(responseCode = "409", description = "El correo ya pertenece a otra cuenta")
    public UsuarioResponse editar(@Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado actual,
                                  @Valid @RequestBody PerfilRequest req) {
        return service.actualizarPerfil(actual.id(), req);
    }
}
