package cl.kiltro.ventas.dto;

import cl.kiltro.ventas.model.Boleta;
import cl.kiltro.ventas.model.EstadoBoleta;

import java.time.LocalDateTime;
import java.util.List;

public record BoletaResponse(
        Long id,
        String codigo,
        LocalDateTime fecha,
        EstadoBoleta estado,
        Integer total,
        Long usuarioId,
        Cliente cliente,
        Direccion direccion,
        List<Item> items
) {
    public record Cliente(String nombre, String apellidos, String correo) {
    }

    public record Direccion(String calle, String departamento, String region, String comuna, String indicaciones) {
    }

    public record Item(Long productoId, String nombre, Integer precio, Integer cantidad, Integer subtotal) {
    }

    public static BoletaResponse from(Boleta b) {
        return new BoletaResponse(
                b.getId(), codigo(b.getId()), b.getFecha(), b.getEstado(), b.getTotal(), b.getUsuarioId(),
                new Cliente(b.getClienteNombre(), b.getClienteApellidos(), b.getClienteCorreo()),
                new Direccion(b.getCalle(), b.getDepartamento(), b.getRegion(), b.getComuna(), b.getIndicaciones()),
                b.getDetalles().stream()
                        .map(d -> new Item(d.getProductoId(), d.getNombreProducto(), d.getPrecioUnitario(),
                                d.getCantidad(), d.getSubtotal()))
                        .toList());
    }

    static String codigo(Long id) {
        return "ORDER" + (10000 + id);
    }
}
