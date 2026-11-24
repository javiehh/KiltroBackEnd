package cl.kiltro.productos.controller;

import cl.kiltro.productos.dto.ProductoRequest;
import cl.kiltro.productos.dto.ProductoResponse;
import cl.kiltro.productos.service.ProductoService;
import cl.kiltro.productos.config.OpenApiConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/productos")
@RequiredArgsConstructor
@Tag(name = "Productos", description = "Catálogo público; administración solo ADMIN")
public class ProductoController {

    private final ProductoService service;

    @GetMapping
    @Operation(summary = "Catálogo completo, o filtrado por categoría y/o texto (público)")
    public List<ProductoResponse> listar(
            @Parameter(description = "Opcional: id de la categoría") @RequestParam(required = false) Long categoriaId,
            @Parameter(description = "Opcional: texto a buscar en el nombre o el código") @RequestParam(required = false) String q) {
        return service.listar(categoriaId, q);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle de un producto (público)")
    @ApiResponse(responseCode = "404", description = "El producto no existe")
    public ProductoResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @GetMapping("/ofertas")
    @Operation(summary = "Productos en oferta (público)")
    public List<ProductoResponse> ofertas() {
        return service.ofertas();
    }

    @GetMapping("/criticos")
    @SecurityRequirement(name = OpenApiConfig.BEARER)
    @Operation(summary = "Productos con stock igual o menor a su stock crítico (ADMIN)")
    public List<ProductoResponse> criticos() {
        return service.criticos();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @SecurityRequirement(name = OpenApiConfig.BEARER)
    @Operation(summary = "Crear producto (ADMIN)")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    @ApiResponse(responseCode = "404", description = "La categoría no existe")
    @ApiResponse(responseCode = "409", description = "Código repetido")
    public ProductoResponse crear(@Valid @RequestBody ProductoRequest req) {
        return service.crear(req);
    }

    @PutMapping("/{id}")
    @SecurityRequirement(name = OpenApiConfig.BEARER)
    @Operation(summary = "Editar producto (ADMIN)")
    @ApiResponse(responseCode = "404", description = "El producto o la categoría no existe")
    @ApiResponse(responseCode = "409", description = "Código repetido")
    public ProductoResponse actualizar(@PathVariable Long id, @Valid @RequestBody ProductoRequest req) {
        return service.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @SecurityRequirement(name = OpenApiConfig.BEARER)
    @Operation(summary = "Eliminar producto (ADMIN)")
    @ApiResponse(responseCode = "404", description = "El producto no existe")
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
