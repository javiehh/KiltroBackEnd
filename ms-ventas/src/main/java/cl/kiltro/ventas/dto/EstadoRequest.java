package cl.kiltro.ventas.dto;

import cl.kiltro.ventas.model.EstadoBoleta;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record EstadoRequest(
        @Schema(example = "ENVIADA", description = "PAGADA, ENVIADA, ENTREGADA o ANULADA")
        @NotNull(message = "El estado es obligatorio")
        EstadoBoleta estado
) {
}
