package cl.kiltro.productos.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Reglas que dependen solo de los datos del producto. No necesitan Spring ni base de datos. */
class ProductoTest {

    @Test
    void precioFinal_conOferta_aplicaElDescuentoYRedondeaComoElFrontend() {
        Producto p = Producto.builder().precio(34990).descuento(15).build();

        assertThat(p.enOferta()).isTrue();
        assertThat(p.precioFinal()).isEqualTo(29742); // 34990 * 0,85 = 29741,5 -> 29742
    }

    @Test
    void precioFinal_sinDescuento_esElPrecioNormal() {
        Producto p = Producto.builder().precio(12500).build();

        assertThat(p.enOferta()).isFalse();
        assertThat(p.precioFinal()).isEqualTo(12500);
    }

    @Test
    void critico_cuandoElStockLlegaAlStockCritico() {
        assertThat(Producto.builder().stock(3).stockCritico(4).build().critico()).isTrue();
        assertThat(Producto.builder().stock(4).stockCritico(4).build().critico()).isTrue();
        assertThat(Producto.builder().stock(5).stockCritico(4).build().critico()).isFalse();
    }
}
