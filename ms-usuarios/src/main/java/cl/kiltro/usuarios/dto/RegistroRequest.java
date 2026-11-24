package cl.kiltro.usuarios.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/** Registro público desde la tienda. NO trae rol: siempre se crea un CLIENTE. */
public record RegistroRequest(
        @Schema(example = "218765432", description = "Sin puntos ni guion")
        @NotBlank(message = "El RUN es obligatorio")
        @Size(max = 15, message = "El RUN es demasiado largo")
        String run,

        @Schema(example = "Ana")
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 50, message = "El nombre no puede superar los 50 caracteres")
        String nombre,

        @Schema(example = "Pérez Soto")
        @NotBlank(message = "Los apellidos son obligatorios")
        @Size(max = 100, message = "Los apellidos no pueden superar los 100 caracteres")
        String apellidos,

        @Schema(example = "ana@gmail.com")
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene un formato válido")
        @Size(max = 100, message = "El correo no puede superar los 100 caracteres")
        String correo,

        @Schema(example = "ana123")
        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 4, max = 10, message = "La contraseña debe tener entre 4 y 10 caracteres")
        String password,

        @Schema(example = "Región Metropolitana de Santiago")
        @NotBlank(message = "La región es obligatoria")
        @Size(max = 100, message = "La región no puede superar los 100 caracteres")
        String region,

        @Schema(example = "Ñuñoa")
        @NotBlank(message = "La comuna es obligatoria")
        @Size(max = 100, message = "La comuna no puede superar los 100 caracteres")
        String comuna,

        @Schema(example = "Av. Irarrázaval 1234")
        @NotBlank(message = "La dirección es obligatoria")
        @Size(max = 300, message = "La dirección no puede superar los 300 caracteres")
        String direccion,

        @Schema(example = "2003-04-15", description = "Opcional. Formato AAAA-MM-DD")
        @PastOrPresent(message = "La fecha de nacimiento no puede ser futura")
        LocalDate fechaNacimiento
) {
}
