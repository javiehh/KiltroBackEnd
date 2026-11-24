package cl.kiltro.ventas.service;

import cl.kiltro.ventas.dto.ResumenVentasResponse;
import cl.kiltro.ventas.model.EstadoBoleta;
import cl.kiltro.ventas.repository.BoletaRepository;
import cl.kiltro.ventas.repository.DetalleBoletaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReporteServiceTest {

    @Mock
    BoletaRepository boletaRepo;
    @Mock
    DetalleBoletaRepository detalleRepo;
    @InjectMocks
    ReporteService service;

    @Test
    void resumen_calculaTotalesTicketPromedioYMasVendidos() {
        when(boletaRepo.countByEstadoNot(EstadoBoleta.ANULADA)).thenReturn(4L);
        when(boletaRepo.sumarTotalExcluyendo(EstadoBoleta.ANULADA)).thenReturn(100000L);
        when(detalleRepo.masVendidos(eq(EstadoBoleta.ANULADA), any(Pageable.class)))
                .thenReturn(List.<Object[]>of(new Object[]{"Alimento", 7L}, new Object[]{"Correa", 3L}));

        ResumenVentasResponse r = service.resumen();

        assertThat(r.cantidadOrdenes()).isEqualTo(4);
        assertThat(r.totalVentas()).isEqualTo(100000);
        assertThat(r.ticketPromedio()).isEqualTo(25000);
        assertThat(r.masVendidos()).hasSize(2);
        assertThat(r.masVendidos().get(0).nombre()).isEqualTo("Alimento");
        assertThat(r.masVendidos().get(0).cantidad()).isEqualTo(7);
    }

    @Test
    void resumen_sinVentas_devuelveCerosSinDividirPorCero() {
        when(boletaRepo.countByEstadoNot(EstadoBoleta.ANULADA)).thenReturn(0L);
        when(boletaRepo.sumarTotalExcluyendo(EstadoBoleta.ANULADA)).thenReturn(null);

        ResumenVentasResponse r = service.resumen();

        assertThat(r.cantidadOrdenes()).isZero();
        assertThat(r.totalVentas()).isZero();
        assertThat(r.ticketPromedio()).isZero();
        assertThat(r.masVendidos()).isEmpty();
    }
}
