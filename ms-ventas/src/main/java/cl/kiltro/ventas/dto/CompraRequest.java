package cl.kiltro.ventas.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Lo que el frontend envía al comprar. Fíjate que NO hay precios ni total:
 * solo productoId y cantidad. El precio lo pone el backend, así nadie puede comprar a $1 editando la petición.
 */
public record CompraRequest(
        @Valid @NotNull(message = "Los datos del cliente son obligatorios") Cliente cliente,
        @Valid @NotNull(message = "La dirección es obligatoria") Direccion direccion,
        @NotEmpty(message = "El carrito está vacío")
        @Size(max = 50, message = "Máximo 50 productos distintos por compra")
        List<@Valid Item> items
) {
    public record Cliente(
            @Schema(example = "Pedro")
            @NotBlank(message = "El nombre es obligatorio")
            @Size(max = 50, message = "El nombre no puede superar los 50 caracteres")
            String nombre,

            @Schema(example = "Pérez")
            @NotBlank(message = "Los apellidos son obligatorios")
            @Size(max = 100, message = "Los apellidos no pueden superar los 100 caracteres")
            String apellidos,

            @Schema(example = "pedro@gmail.com")
            @NotBlank(message = "El correo es obligatorio")
            @Email(message = "El correo no tiene un formato válido")
            @Size(max = 100, message = "El correo no puede superar los 100 caracteres")
            String correo
    ) {
    }

    public record Direccion(
            @Schema(example = "Los Crisantemos 123")
            @NotBlank(message = "La calle es obligatoria")
            @Size(max = 300, message = "La calle no puede superar los 300 caracteres")
            String calle,

            @Schema(example = "Depto 603")
            @Size(max = 20, message = "El departamento no puede superar los 20 caracteres")
            String departamento,

            @Schema(example = "Región Metropolitana de Santiago")
            @NotBlank(message = "La región es obligatoria")
            @Size(max = 100, message = "La región no puede superar los 100 caracteres")
            String region,

            @Schema(example = "Ñuñoa")
            @NotBlank(message = "La comuna es obligatoria")
            @Size(max = 100, message = "La comuna no puede superar los 100 caracteres")
            String comuna,

            @Schema(example = "Dejar con el conserje")
            @Size(max = 300, message = "Las indicaciones no pueden superar los 300 caracteres")
            String indicaciones
    ) {
    }

    public record Item(
            @Schema(example = "1")
            @NotNull(message = "El producto es obligatorio")
            Long productoId,

            @Schema(example = "2")
            @NotNull(message = "La cantidad es obligatoria")
            @Min(value = 1, message = "La cantidad debe ser al menos 1")
            Integer cantidad
    ) {
    }
}
