package cl.kiltro.productos.dto;

import cl.kiltro.productos.model.Producto;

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
    public static ProductoResponse from(Producto p) {
        return new ProductoResponse(
                p.getId(), p.getCodigo(), p.getNombre(), p.getDescripcion(),
                p.getPrecio(), p.getDescuento(), p.enOferta(), p.precioFinal(),
                p.getStock(), p.getStockCritico(), p.critico(),
                MediaDto.from(p.getMedia()),
                p.getCategoria().getId(), p.getCategoria().getNombre());
    }
}
