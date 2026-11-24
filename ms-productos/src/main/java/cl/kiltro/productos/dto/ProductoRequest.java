package cl.kiltro.productos.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Lo que el cliente ENVÍA para crear o editar un producto. */
public record ProductoRequest(
        @Schema(example = "PER-004")
        @NotBlank(message = "El código es obligatorio")
        @Size(min = 3, max = 20, message = "El código debe tener entre 3 y 20 caracteres")
        String codigo,

        @Schema(example = "Pelota de goma resistente")
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
        String nombre,

        @Schema(example = "Ideal para jugar y morder sin riesgo.")
        @Size(max = 500, message = "La descripción no puede superar los 500 caracteres")
        String descripcion,

        @Schema(example = "6990")
        @NotNull(message = "El precio es obligatorio")
        @Min(value = 0, message = "El precio no puede ser negativo")
        Integer precio,

        @Schema(example = "15", description = "Opcional. Porcentaje de descuento de 1 a 90; 0 o vacío = sin oferta")
        @Min(value = 0, message = "El descuento no puede ser negativo")
        @Max(value = 90, message = "El descuento no puede superar el 90%")
        Integer descuento,

        @Schema(example = "20")
        @NotNull(message = "El stock es obligatorio")
        @Min(value = 0, message = "El stock no puede ser negativo")
        Integer stock,

        @Schema(example = "4", description = "Opcional. Si no se envía queda en 0")
        @Min(value = 0, message = "El stock crítico no puede ser negativo")
        Integer stockCritico,

        @Schema(example = "https://images.unsplash.com/photo-1.jpg", description = "Opcional. Si no se envía, se usa un ícono")
        @Size(max = 500, message = "La URL de la imagen no puede superar los 500 caracteres")
        String imagenUrl,

        @Schema(example = "1")
        @NotNull(message = "La categoría es obligatoria")
        Long categoriaId
) {
}
