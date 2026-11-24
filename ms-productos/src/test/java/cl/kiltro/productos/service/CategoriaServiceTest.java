package cl.kiltro.productos.service;

import cl.kiltro.productos.dto.CategoriaRequest;
import cl.kiltro.productos.dto.CategoriaResponse;
import cl.kiltro.productos.exception.ReglaNegocioException;
import cl.kiltro.productos.model.Categoria;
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

@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {

    @Mock
    CategoriaRepository categoriaRepo;
    @Mock
    ProductoRepository productoRepo;
    @InjectMocks
    CategoriaService service;

    @Test
    void eliminar_categoriaConProductos_lanzaReglaNegocioYNoElimina() {
        Categoria perros = Categoria.builder().id(1L).nombre("Perros").build();
        when(categoriaRepo.findById(1L)).thenReturn(Optional.of(perros));
        when(productoRepo.countByCategoriaId(1L)).thenReturn(3L);

        assertThatThrownBy(() -> service.eliminar(1L))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("3 producto(s)");
        verify(categoriaRepo, never()).delete(any());
    }

    @Test
    void eliminar_categoriaSinProductos_laElimina() {
        Categoria aves = Categoria.builder().id(3L).nombre("Aves").build();
        when(categoriaRepo.findById(3L)).thenReturn(Optional.of(aves));
        when(productoRepo.countByCategoriaId(3L)).thenReturn(0L);

        service.eliminar(3L);

        verify(categoriaRepo).delete(aves);
    }

    @Test
    void crear_nombreRepetido_lanzaReglaNegocio() {
        Categoria existente = Categoria.builder().id(5L).nombre("Perros").build();
        when(categoriaRepo.findByNombreIgnoreCase("perros")).thenReturn(Optional.of(existente));

        assertThatThrownBy(() -> service.crear(new CategoriaRequest("perros", "Descripción", null, null)))
                .isInstanceOf(ReglaNegocioException.class);
        verify(categoriaRepo, never()).save(any());
    }

    @Test
    void crear_sinIconoNiColor_usaLosValoresPorDefectoDelFrontend() {
        when(categoriaRepo.findByNombreIgnoreCase("Aves")).thenReturn(Optional.empty());
        when(categoriaRepo.save(any(Categoria.class))).thenAnswer(inv -> inv.getArgument(0));

        CategoriaResponse r = service.crear(new CategoriaRequest("Aves", "Jaulas y alimento", null, null));

        assertThat(r.icono()).isEqualTo("huellas");
        assertThat(r.tile()).isEqualTo("#D9A441");
        assertThat(r.cantidadProductos()).isZero();
    }
}
