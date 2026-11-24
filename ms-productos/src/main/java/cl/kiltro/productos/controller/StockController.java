package cl.kiltro.productos.controller;

import cl.kiltro.productos.dto.StockItemResponse;
import cl.kiltro.productos.dto.StockRequest;
import cl.kiltro.productos.security.ClaveInterna;
import cl.kiltro.productos.service.StockService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Endpoints INTERNOS: los llama ms-ventas, no el navegador. Exigen el encabezado X-Internal-Key. */
@RestController
@RequestMapping("/api/v1/productos/stock")
@RequiredArgsConstructor
@Tag(name = "Stock (interno)", description = "Solo para otros microservicios: requiere el encabezado X-Internal-Key")
public class StockController {

    private final StockService service;
    private final ClaveInterna claveInterna;

    @PostMapping("/descontar")
    @Operation(summary = "Descontar stock de varios productos, todo o nada (interno)",
            description = "Devuelve el nombre y el precio vigente de cada producto descontado")
    @ApiResponse(responseCode = "403", description = "Falta la clave interna o es incorrecta")
    @ApiResponse(responseCode = "404", description = "Un producto no existe")
    @ApiResponse(responseCode = "409", description = "Stock insuficiente: no se descuenta nada")
    public List<StockItemResponse> descontar(
            @RequestHeader(name = ClaveInterna.ENCABEZADO, required = false) String clave,
            @Valid @RequestBody StockRequest req) {
        claveInterna.verificar(clave);
        return service.descontar(req.items());
    }

    @PostMapping("/reponer")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Devolver stock (interno)", description = "Se usa al anular una boleta o si una compra no se pudo guardar")
    @ApiResponse(responseCode = "403", description = "Falta la clave interna o es incorrecta")
    public void reponer(
            @RequestHeader(name = ClaveInterna.ENCABEZADO, required = false) String clave,
            @Valid @RequestBody StockRequest req) {
        claveInterna.verificar(clave);
        service.reponer(req.items());
    }
}
