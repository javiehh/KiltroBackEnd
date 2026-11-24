package cl.kiltro.ventas.dto;

import java.util.List;

/** Reporte para el dashboard. No considera las boletas anuladas. */
public record ResumenVentasResponse(
        long cantidadOrdenes,
        long totalVentas,
        long ticketPromedio,
        List<ProductoVendido> masVendidos
) {
    public record ProductoVendido(String nombre, long cantidad) {
    }
}
