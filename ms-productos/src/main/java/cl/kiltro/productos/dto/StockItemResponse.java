package cl.kiltro.productos.dto;

public record StockItemResponse(Long productoId, String nombre, Integer precioUnitario, Integer cantidad) {
}
