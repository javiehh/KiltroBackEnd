package cl.kiltro.productos.service;

import cl.kiltro.productos.dto.ProductoRequest;
import cl.kiltro.productos.dto.ProductoResponse;
import cl.kiltro.productos.exception.RecursoNoEncontradoException;
import cl.kiltro.productos.exception.ReglaNegocioException;
import cl.kiltro.productos.model.Categoria;
import cl.kiltro.productos.model.Media;
import cl.kiltro.productos.model.Producto;
import cl.kiltro.productos.repository.CategoriaRepository;
import cl.kiltro.productos.repository.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Los repositorios son simulados (mocks): se prueba solo la lógica del service, sin base de datos. */
@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    ProductoRepository productoRepo;
    @Mock
    CategoriaRepository categoriaRepo;
    @InjectMocks
    ProductoService service;

    private Categoria perros() {
        return Categoria.builder().id(1L).nombre("Perros").build();
    }

    private ProductoRequest request(String codigo, int precio, Integer descuento, Integer stockCritico, String imagenUrl) {
        return new ProductoRequest(codigo, "Pelota de goma", "Descripción", precio, descuento, 20, stockCritico, imagenUrl, 1L);
    }

    @Test
    void crear_codigoRepetido_lanzaReglaNegocioYNoGuarda() {
        Producto existente = Producto.builder().id(1L).codigo("PER-004").build();
        when(productoRepo.findByCodigoIgnoreCase("per-004")).thenReturn(Optional.of(existente));

        assertThatThrownBy(() -> service.crear(request("per-004", 6990, null, null, null)))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("PER-004");
        verify(productoRepo, never()).save(any());
    }

    @Test
    void crear_normalizaElCodigoYAplicaValoresPorDefecto() {
        when(productoRepo.findByCodigoIgnoreCase("per-004")).thenReturn(Optional.empty());
        when(categoriaRepo.findById(1L)).thenReturn(Optional.of(perros()));
        when(productoRepo.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        ProductoResponse r = service.crear(request(" per-004 ", 6990, null, null, null));

        assertThat(r.codigo()).isEqualTo("PER-004");
        assertThat(r.descuento()).isZero();
        assertThat(r.oferta()).isFalse();
        assertThat(r.precioFinal()).isEqualTo(6990);
        assertThat(r.stockCritico()).isZero();
        assertThat(r.media().tipo()).isEqualTo("icono");
        assertThat(r.media().icono()).isEqualTo("huellas");
        assertThat(r.categoriaNombre()).isEqualTo("Perros");
    }

    @Test
    void crear_conDescuento_marcaOfertaYCalculaElPrecioFinal() {
        when(productoRepo.findByCodigoIgnoreCase("PER-001")).thenReturn(Optional.empty());
        when(categoriaRepo.findById(1L)).thenReturn(Optional.of(perros()));
        when(productoRepo.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        ProductoResponse r = service.crear(request("PER-001", 34990, 15, 5, null));

        assertThat(r.oferta()).isTrue();
        assertThat(r.precioFinal()).isEqualTo(29742);
    }

    @Test
    void crear_conImagenUrl_guardaUnaFotoConElNombreComoTextoAlternativo() {
        when(productoRepo.findByCodigoIgnoreCase("PER-004")).thenReturn(Optional.empty());
        when(categoriaRepo.findById(1L)).thenReturn(Optional.of(perros()));
        when(productoRepo.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        ProductoResponse r = service.crear(request("PER-004", 6990, null, null, "https://img.test/pelota.jpg"));

        assertThat(r.media().tipo()).isEqualTo("foto");
        assertThat(r.media().url()).isEqualTo("https://img.test/pelota.jpg");
        assertThat(r.media().alt()).isEqualTo("Pelota de goma");
    }

    @Test
    void crear_categoriaInexistente_lanzaNoEncontradoYNoGuarda() {
        when(productoRepo.findByCodigoIgnoreCase("PER-004")).thenReturn(Optional.empty());
        when(categoriaRepo.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.crear(request("PER-004", 6990, null, null, null)))
                .isInstanceOf(RecursoNoEncontradoException.class);
        verify(productoRepo, never()).save(any());
    }

    @Test
    void actualizar_sinImagenUrl_conservaElIconoQueYaTenia() {
        Media hueso = Media.builder().tipo("icono").icono("hueso").tile("#7A4B32").build();
        Producto existente = Producto.builder().id(2L).codigo("PER-002").nombre("Correa").precio(12500)
                .stock(15).stockCritico(3).media(hueso).categoria(perros()).build();
        when(productoRepo.findById(2L)).thenReturn(Optional.of(existente));
        when(productoRepo.findByCodigoIgnoreCase("PER-002")).thenReturn(Optional.of(existente)); // es él mismo
        when(categoriaRepo.findById(1L)).thenReturn(Optional.of(perros()));

        ProductoResponse r = service.actualizar(2L, request("PER-002", 12500, null, 3, null));

        assertThat(r.media().icono()).isEqualTo("hueso");
    }

    @Test
    void actualizar_conElCodigoDeOtroProducto_lanzaReglaNegocio() {
        Producto editado = Producto.builder().id(2L).codigo("PER-002").build();
        Producto otro = Producto.builder().id(1L).codigo("PER-001").build();
        when(productoRepo.findById(2L)).thenReturn(Optional.of(editado));
        when(productoRepo.findByCodigoIgnoreCase("PER-001")).thenReturn(Optional.of(otro));

        assertThatThrownBy(() -> service.actualizar(2L, request("PER-001", 6990, null, null, null)))
                .isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void eliminar_productoInexistente_lanzaNoEncontrado() {
        when(productoRepo.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.eliminar(9L)).isInstanceOf(RecursoNoEncontradoException.class);
        verify(productoRepo, never()).delete(any());
    }
}
