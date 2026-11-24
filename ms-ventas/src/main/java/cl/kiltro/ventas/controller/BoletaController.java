package cl.kiltro.ventas.controller;

import cl.kiltro.ventas.config.OpenApiConfig;
import cl.kiltro.ventas.dto.BoletaResponse;
import cl.kiltro.ventas.dto.CompraRequest;
import cl.kiltro.ventas.dto.EstadoRequest;
import cl.kiltro.ventas.security.UsuarioAutenticado;
import cl.kiltro.ventas.service.BoletaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * El usuario que hace la petición sale SIEMPRE del token JWT (@AuthenticationPrincipal), nunca de un
 * parámetro que el cliente pueda escribir: así nadie puede comprar ni consultar a nombre de otra persona.
 */
@RestController
@RequestMapping("/api/v1/boletas")
@RequiredArgsConstructor
@Tag(name = "Boletas", description = "Compras de la tienda y gestión de órdenes")
public class BoletaController {

    private final BoletaService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @SecurityRequirement(name = OpenApiConfig.BEARER)
    @Operation(summary = "Registrar una compra (público)",
            description = "Recibe solo productoId y cantidad: el precio y el total los calcula el backend. "
                    + "Se puede comprar sin cuenta; si se envía el token, la boleta queda asociada al usuario.")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    @ApiResponse(responseCode = "409", description = "Stock insuficiente o producto inexistente: no se guarda nada")
    @ApiResponse(responseCode = "503", description = "ms-productos no está disponible")
    public BoletaResponse comprar(@Valid @RequestBody CompraRequest req,
                                  @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado actual) {
        Long usuarioId = actual == null ? null : actual.id(); // null = compra sin cuenta
        return service.crearCompra(req, usuarioId);
    }

    @GetMapping("/mias")
    @SecurityRequirement(name = OpenApiConfig.BEARER)
    @Operation(summary = "Mis compras (con sesión)")
    @ApiResponse(responseCode = "401", description = "Sin token, vencido o inválido")
    public List<BoletaResponse> misCompras(@Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado actual) {
        return service.porUsuario(actual.id());
    }

    @GetMapping
    @SecurityRequirement(name = OpenApiConfig.BEARER)
    @Operation(summary = "Listar todas las boletas (ADMIN, VENDEDOR)")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    public List<BoletaResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    @SecurityRequirement(name = OpenApiConfig.BEARER)
    @Operation(summary = "Ver una boleta (ADMIN, VENDEDOR o el cliente dueño)")
    @ApiResponse(responseCode = "403", description = "La boleta pertenece a otro usuario")
    @ApiResponse(responseCode = "404", description = "La boleta no existe")
    public BoletaResponse obtener(@PathVariable Long id,
                                  @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado actual) {
        return service.obtener(id, actual);
    }

    @GetMapping("/usuario/{usuarioId}")
    @SecurityRequirement(name = OpenApiConfig.BEARER)
    @Operation(summary = "Historial de compras de un usuario (ADMIN)")
    public List<BoletaResponse> porUsuario(@PathVariable Long usuarioId) {
        return service.porUsuario(usuarioId);
    }

    @PatchMapping("/{id}/estado")
    @SecurityRequirement(name = OpenApiConfig.BEARER)
    @Operation(summary = "Cambiar estado: PAGADA, ENVIADA, ENTREGADA o ANULADA (ADMIN)",
            description = "Al anular, el stock vuelve al inventario. Una boleta anulada no se puede modificar.")
    @ApiResponse(responseCode = "404", description = "La boleta no existe")
    @ApiResponse(responseCode = "409", description = "La boleta ya está anulada")
    @ApiResponse(responseCode = "503", description = "ms-productos no está disponible (no se puede devolver el stock)")
    public BoletaResponse cambiarEstado(@PathVariable Long id, @Valid @RequestBody EstadoRequest req) {
        return service.cambiarEstado(id, req.estado());
    }
}
