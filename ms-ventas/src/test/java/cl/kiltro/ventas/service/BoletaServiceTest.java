package cl.kiltro.ventas.service;

import cl.kiltro.ventas.client.ProductosClient;
import cl.kiltro.ventas.client.ProductosClient.ItemDescontado;
import cl.kiltro.ventas.client.ProductosClient.ItemStock;
import cl.kiltro.ventas.dto.BoletaResponse;
import cl.kiltro.ventas.dto.CompraRequest;
import cl.kiltro.ventas.exception.AccesoDenegadoException;
import cl.kiltro.ventas.exception.RecursoNoEncontradoException;
import cl.kiltro.ventas.exception.ReglaNegocioException;
import cl.kiltro.ventas.exception.ServicioNoDisponibleException;
import cl.kiltro.ventas.model.Boleta;
import cl.kiltro.ventas.model.DetalleBoleta;
import cl.kiltro.ventas.model.EstadoBoleta;
import cl.kiltro.ventas.repository.BoletaRepository;
import cl.kiltro.ventas.security.UsuarioAutenticado;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * ms-productos y la base de datos son simulados: se prueba solo la lógica de la compra,
 * incluidos los caminos de error (sin stock, servicio caído y fallo al guardar).
 */
@ExtendWith(MockitoExtension.class)
class BoletaServiceTest {

    @Mock
    BoletaRepository boletaRepo;
    @Mock
    ProductosClient productosClient;
    @InjectMocks
    BoletaService service;

    @Captor
    ArgumentCaptor<List<ItemStock>> pedido;

    private CompraRequest compra(CompraRequest.Item... items) {
        return new CompraRequest(
                new CompraRequest.Cliente("Pedro", "Pérez", "Pedro@Gmail.com"),
                new CompraRequest.Direccion("Los Crisantemos 123", " ", "Región Metropolitana de Santiago", "Ñuñoa", null),
                List.of(items));
    }

    private Boleta boletaPagada() {
        Boleta b = new Boleta();
        b.setId(1L);
        b.setFecha(LocalDateTime.now());
        b.setEstado(EstadoBoleta.PAGADA);
        b.setTotal(71984);
        b.agregarDetalle(new DetalleBoleta(1L, "Alimento premium", 2, 29742));
        b.agregarDetalle(new DetalleBoleta(2L, "Correa + collar", 1, 12500));
        return b;
    }

    private void guardarAsignandoId() {
        when(boletaRepo.save(any(Boleta.class))).thenAnswer(inv -> {
            Boleta b = inv.getArgument(0);
            b.setId(1L);
            return b;
        });
    }

    // ------------------------------------------------------------------ compra

    @Test
    void crearCompra_usaLosPreciosDeMsProductosYCalculaElTotal() {
        when(productosClient.descontarStock(any())).thenReturn(List.of(
                new ItemDescontado(1L, "Alimento premium", 29742, 2),   // precio con oferta
                new ItemDescontado(2L, "Correa + collar", 12500, 1)));
        guardarAsignandoId();

        BoletaResponse r = service.crearCompra(
                compra(new CompraRequest.Item(1L, 2), new CompraRequest.Item(2L, 1)), 5L);

        assertThat(r.total()).isEqualTo(71984); // 2 * 29742 + 12500
        assertThat(r.estado()).isEqualTo(EstadoBoleta.PAGADA);
        assertThat(r.codigo()).isEqualTo("ORDER10001");
        assertThat(r.usuarioId()).isEqualTo(5L);
        assertThat(r.items()).hasSize(2);
        assertThat(r.items().get(0).subtotal()).isEqualTo(59484);
        assertThat(r.cliente().correo()).isEqualTo("pedro@gmail.com"); // normalizado a minúsculas
        assertThat(r.direccion().departamento()).isNull();             // " " se guarda como null
    }

    @Test
    void crearCompra_sinSesion_guardaLaBoletaSinUsuario() {
        when(productosClient.descontarStock(any())).thenReturn(List.of(new ItemDescontado(1L, "Alimento", 1000, 1)));
        guardarAsignandoId();

        BoletaResponse r = service.crearCompra(compra(new CompraRequest.Item(1L, 1)), null);

        assertThat(r.usuarioId()).isNull();
    }

    @Test
    void crearCompra_conElMismoProductoRepetido_sumaLasCantidades() {
        when(productosClient.descontarStock(any())).thenReturn(List.of(new ItemDescontado(1L, "Alimento", 1000, 5)));
        guardarAsignandoId();

        service.crearCompra(compra(new CompraRequest.Item(1L, 2), new CompraRequest.Item(1L, 3)), null);

        verify(productosClient).descontarStock(pedido.capture());
        assertThat(pedido.getValue()).containsExactly(new ItemStock(1L, 5));
    }

    @Test
    void crearCompra_sinStock_noCreaLaBoletaNiDevuelveStock() {
        when(productosClient.descontarStock(any())).thenThrow(new ReglaNegocioException("Stock insuficiente de Alimento"));

        assertThatThrownBy(() -> service.crearCompra(compra(new CompraRequest.Item(1L, 99)), null))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("Stock insuficiente");
        verify(boletaRepo, never()).save(any());
        verify(productosClient, never()).reponerStock(any()); // no se descontó nada, no hay que devolver nada
    }

    @Test
    void crearCompra_msProductosCaido_propagaElErrorYNoGuarda() {
        when(productosClient.descontarStock(any())).thenThrow(new ServicioNoDisponibleException("caído"));

        assertThatThrownBy(() -> service.crearCompra(compra(new CompraRequest.Item(1L, 1)), null))
                .isInstanceOf(ServicioNoDisponibleException.class);
        verify(boletaRepo, never()).save(any());
    }

    @Test
    void crearCompra_siFallaElGuardado_compensaDevolviendoElStock() {
        when(productosClient.descontarStock(any())).thenReturn(List.of(new ItemDescontado(1L, "Alimento", 1000, 2)));
        when(boletaRepo.save(any(Boleta.class))).thenThrow(new RuntimeException("BD caída"));

        assertThatThrownBy(() -> service.crearCompra(compra(new CompraRequest.Item(1L, 2)), null))
                .hasMessage("BD caída");

        verify(productosClient).reponerStock(pedido.capture());
        assertThat(pedido.getValue()).containsExactly(new ItemStock(1L, 2));
    }

    // ------------------------------------------------------------------ estados

    @Test
    void cambiarEstado_aAnulada_devuelveElStockYCambiaElEstado() {
        Boleta b = boletaPagada();
        when(boletaRepo.buscarParaActualizar(1L)).thenReturn(Optional.of(b));

        BoletaResponse r = service.cambiarEstado(1L, EstadoBoleta.ANULADA);

        verify(productosClient).reponerStock(pedido.capture());
        assertThat(pedido.getValue()).containsExactly(new ItemStock(1L, 2), new ItemStock(2L, 1));
        assertThat(r.estado()).isEqualTo(EstadoBoleta.ANULADA);
    }

    @Test
    void cambiarEstado_boletaYaAnulada_lanzaReglaNegocioSinTocarElStock() {
        Boleta b = boletaPagada();
        b.setEstado(EstadoBoleta.ANULADA);
        when(boletaRepo.buscarParaActualizar(1L)).thenReturn(Optional.of(b));

        assertThatThrownBy(() -> service.cambiarEstado(1L, EstadoBoleta.ENVIADA))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("anulada");
        verify(productosClient, never()).reponerStock(any());
    }

    @Test
    void cambiarEstado_aAnuladaConMsProductosCaido_dejaLaBoletaComoEstaba() {
        Boleta b = boletaPagada();
        when(boletaRepo.buscarParaActualizar(1L)).thenReturn(Optional.of(b));
        doThrow(new ServicioNoDisponibleException("caído")).when(productosClient).reponerStock(any());

        assertThatThrownBy(() -> service.cambiarEstado(1L, EstadoBoleta.ANULADA))
                .isInstanceOf(ServicioNoDisponibleException.class);
        assertThat(b.getEstado()).isEqualTo(EstadoBoleta.PAGADA);
    }

    @Test
    void cambiarEstado_aEnviada_noTocaElStock() {
        Boleta b = boletaPagada();
        when(boletaRepo.buscarParaActualizar(1L)).thenReturn(Optional.of(b));

        BoletaResponse r = service.cambiarEstado(1L, EstadoBoleta.ENVIADA);

        assertThat(r.estado()).isEqualTo(EstadoBoleta.ENVIADA);
        verify(productosClient, never()).reponerStock(any());
    }

    // ------------------------------------------------------------------ quién puede ver una boleta

    private final UsuarioAutenticado pedro = new UsuarioAutenticado(5L, "pedro@gmail.com", "CLIENTE");

    @Test
    void obtener_boletaInexistente_lanzaNoEncontrado() {
        when(boletaRepo.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.obtener(9L, pedro)).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void obtener_clienteDuenoDeLaBoleta_laVe() {
        Boleta b = boletaPagada();
        b.setUsuarioId(5L);
        when(boletaRepo.findById(1L)).thenReturn(Optional.of(b));

        assertThat(service.obtener(1L, pedro).id()).isEqualTo(1L);
    }

    @Test
    void obtener_clienteQueNoEsElDueno_lanzaAccesoDenegado() {
        Boleta b = boletaPagada();
        b.setUsuarioId(7L); // es de otro cliente
        when(boletaRepo.findById(1L)).thenReturn(Optional.of(b));

        assertThatThrownBy(() -> service.obtener(1L, pedro))
                .isInstanceOf(AccesoDenegadoException.class);
    }

    @Test
    void obtener_boletaDeCompraSinCuenta_unClienteNoLaVe() {
        Boleta b = boletaPagada(); // usuarioId = null: se compró sin sesión
        when(boletaRepo.findById(1L)).thenReturn(Optional.of(b));

        assertThatThrownBy(() -> service.obtener(1L, pedro))
                .isInstanceOf(AccesoDenegadoException.class);
    }

    @Test
    void obtener_personalDeLaTienda_veCualquierBoleta() {
        Boleta b = boletaPagada();
        b.setUsuarioId(7L);
        when(boletaRepo.findById(1L)).thenReturn(Optional.of(b));
        UsuarioAutenticado vendedor = new UsuarioAutenticado(2L, "camila@gmail.com", "VENDEDOR");

        assertThat(service.obtener(1L, vendedor).id()).isEqualTo(1L);
    }
}
