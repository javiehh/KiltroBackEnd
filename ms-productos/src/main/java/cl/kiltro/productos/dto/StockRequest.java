package cl.kiltro.productos.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

/** Cuerpo de las operaciones de stock: todos los productos de una compra viajan juntos. */
public record StockRequest(
        @NotEmpty(message = "Debe indicar al menos un producto")
        @Size(max = 50, message = "Máximo 50 productos distintos por operación")
        List<@Valid StockItemRequest> items
) {
}
