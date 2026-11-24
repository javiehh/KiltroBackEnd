package cl.kiltro.ventas.service;

import cl.kiltro.ventas.dto.ResumenVentasResponse;
import cl.kiltro.ventas.model.EstadoBoleta;
import cl.kiltro.ventas.repository.BoletaRepository;
import cl.kiltro.ventas.repository.DetalleBoletaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Reportes para el dashboard. Las boletas anuladas no cuentan como venta. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReporteService {

    private static final int TOP_PRODUCTOS = 10;

    private final BoletaRepository boletaRepo;
    private final DetalleBoletaRepository detalleRepo;

    public ResumenVentasResponse resumen() {
        long cantidad = boletaRepo.countByEstadoNot(EstadoBoleta.ANULADA);
        Long suma = boletaRepo.sumarTotalExcluyendo(EstadoBoleta.ANULADA); // null si no hay boletas
        long total = suma == null ? 0 : suma;
        long ticketPromedio = cantidad == 0 ? 0 : Math.round((double) total / cantidad);

        List<ResumenVentasResponse.ProductoVendido> masVendidos = detalleRepo
                .masVendidos(EstadoBoleta.ANULADA, PageRequest.of(0, TOP_PRODUCTOS))
                .stream()
                .map(fila -> new ResumenVentasResponse.ProductoVendido((String) fila[0], ((Number) fila[1]).longValue()))
                .toList();
        return new ResumenVentasResponse(cantidad, total, ticketPromedio, masVendidos);
    }
}
