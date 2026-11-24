package cl.kiltro.productos.dto;

/**
 * Lo que se descontó, con el nombre y el precio que tenía el producto EN ESE MOMENTO.
 * ms-ventas copia estos valores en la boleta.
 */
public record StockItemResponse(Long productoId, String nombre, Integer precioUnitario, Integer cantidad) {
}
