package cl.kiltro.productos.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/** Prueba las anotaciones de validación del DTO (lo que @Valid revisa en el controller y responde 400). */
class ProductoRequestValidationTest {

    private static Validator validator;

    @BeforeAll
    static void crearValidador() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    private Set<String> camposInvalidos(ProductoRequest req) {
        return validator.validate(req).stream()
                .map(v -> v.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }

    private ProductoRequest request(String codigo, Integer precio, Integer descuento, Long categoriaId) {
        return new ProductoRequest(codigo, "Pelota de goma", "Descripción", precio, descuento, 20, 4, null, categoriaId);
    }

    @Test
    void requestCorrecto_noTieneErrores() {
        assertThat(camposInvalidos(request("PER-004", 6990, 15, 1L))).isEmpty();
    }

    @Test
    void descuentoMayorA90_esInvalido() {
        assertThat(camposInvalidos(request("PER-004", 6990, 91, 1L))).containsExactly("descuento");
    }

    @Test
    void descuentoDe90_esElMaximoPermitido() {
        assertThat(camposInvalidos(request("PER-004", 6990, 90, 1L))).isEmpty();
    }

    @Test
    void precioNegativo_esInvalido() {
        assertThat(camposInvalidos(request("PER-004", -1, null, 1L))).containsExactly("precio");
    }

    @Test
    void codigoDemasiadoCorto_esInvalido() {
        assertThat(camposInvalidos(request("AB", 6990, null, 1L))).containsExactly("codigo");
    }

    @Test
    void sinCategoria_esInvalido() {
        assertThat(camposInvalidos(request("PER-004", 6990, null, null))).containsExactly("categoriaId");
    }
}
