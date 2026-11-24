package cl.kiltro.productos.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Lo que el cliente ENVÍA para crear o editar una categoría. Las validaciones corren con @Valid en el controller. */
public record CategoriaRequest(
        @Schema(example = "Perros")
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 50, message = "El nombre no puede superar los 50 caracteres")
        String nombre,

        @Schema(example = "Alimento, paseo y juegos para tu perro.")
        @NotBlank(message = "La descripción es obligatoria")
        @Size(max = 200, message = "La descripción no puede superar los 200 caracteres")
        String descripcion,

        @Schema(example = "huellas", description = "Opcional. Clave del ícono que dibuja el frontend")
        @Size(max = 30, message = "El ícono no puede superar los 30 caracteres")
        String icono,

        @Schema(example = "#D9A441", description = "Opcional. Color de la tarjeta en formato #RRGGBB")
        @Pattern(regexp = "^#[0-9a-fA-F]{6}$", message = "El color debe tener el formato #RRGGBB")
        String tile
) {
}
