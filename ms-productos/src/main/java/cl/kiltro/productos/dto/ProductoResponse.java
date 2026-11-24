package cl.kiltro.productos.dto;

import cl.kiltro.productos.model.Producto;

/** Lo que la API DEVUELVE de un producto. Incluye los valores calculados que el frontend necesita mostrar. */
public record ProductoResponse(
        Long id,
        String codigo,
        String nombre,
        String descripcion,
        Integer precio,
        Integer descuento,
        boolean oferta,
        Integer precioFinal,
        Integer stock,
        Integer stockCritico,
        boolean critico,
        MediaDto media,
        Long categoriaId,
        String categoriaNombre
) {
    /** Debe llamarse dentro de una transacción: lee la categoría (relación LAZY). */
    public static ProductoResponse from(Producto p) {
        return new ProductoResponse(
                p.getId(), p.getCodigo(), p.getNombre(), p.getDescripcion(),
                p.getPrecio(), p.getDescuento(), p.enOferta(), p.precioFinal(),
                p.getStock(), p.getStockCritico(), p.critico(),
                MediaDto.from(p.getMedia()),
                p.getCategoria().getId(), p.getCategoria().getNombre());
    }
}
