package cl.kiltro.productos.service;

import cl.kiltro.productos.dto.StockItemRequest;
import cl.kiltro.productos.dto.StockItemResponse;
import cl.kiltro.productos.exception.RecursoNoEncontradoException;
import cl.kiltro.productos.exception.ReglaNegocioException;
import cl.kiltro.productos.model.Producto;
import cl.kiltro.productos.repository.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StockServiceTest {

    @Mock
    ProductoRepository productoRepo;
    @InjectMocks
    StockService service;

    private Producto alimento(int stock) {
        return Producto.builder().id(1L).nombre("Alimento premium").precio(34990).descuento(15)
                .stock(stock).stockCritico(5).build();
    }

    @Test
    void descontar_conOferta_devuelveElPrecioFinalYBajaElStock() {
        Producto p = alimento(24);
        when(productoRepo.buscarParaActualizar(1L)).thenReturn(Optional.of(p));

        List<StockItemResponse> r = service.descontar(List.of(new StockItemRequest(1L, 2)));

        assertThat(r).hasSize(1);
        assertThat(r.get(0).precioUnitario()).isEqualTo(29742); // precio con 15% de descuento
        assertThat(r.get(0).cantidad()).isEqualTo(2);
        assertThat(p.getStock()).isEqualTo(22);
    }

    @Test
    void descontar_sinStockSuficiente_lanzaReglaNegocioYNoCambiaElStock() {
        Producto p = alimento(3);
        when(productoRepo.buscarParaActualizar(1L)).thenReturn(Optional.of(p));

        assertThatThrownBy(() -> service.descontar(List.of(new StockItemRequest(1L, 5))))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("quedan 3")
                .hasMessageContaining("pidieron 5");
        assertThat(p.getStock()).isEqualTo(3);
    }

    @Test
    void descontar_productoInexistente_lanzaNoEncontrado() {
        when(productoRepo.buscarParaActualizar(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.descontar(List.of(new StockItemRequest(99L, 1))))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void descontar_sumaLasCantidadesDelMismoProducto() {
        Producto p = alimento(24);
        when(productoRepo.buscarParaActualizar(1L)).thenReturn(Optional.of(p));

        List<StockItemResponse> r = service.descontar(List.of(new StockItemRequest(1L, 2), new StockItemRequest(1L, 3)));

        assertThat(r).hasSize(1);
        assertThat(r.get(0).cantidad()).isEqualTo(5);
        assertThat(p.getStock()).isEqualTo(19);
    }

    @Test
    void reponer_sumaElStockDevuelto() {
        Producto p = alimento(10);
        when(productoRepo.buscarParaActualizar(1L)).thenReturn(Optional.of(p));

        service.reponer(List.of(new StockItemRequest(1L, 4)));

        assertThat(p.getStock()).isEqualTo(14);
    }

    @Test
    void reponer_productoYaEliminado_seIgnoraSinFallar() {
        when(productoRepo.buscarParaActualizar(99L)).thenReturn(Optional.empty());

        service.reponer(List.of(new StockItemRequest(99L, 2))); // no lanza excepción
    }
}
