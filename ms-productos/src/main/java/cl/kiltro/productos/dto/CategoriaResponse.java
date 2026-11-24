package cl.kiltro.productos.dto;

import cl.kiltro.productos.model.Categoria;

/** Lo que la API DEVUELVE. Nunca se devuelve la entidad directamente. */
public record CategoriaResponse(Long id, String nombre, String descripcion, String icono, String tile,
                                long cantidadProductos) {

    public static CategoriaResponse from(Categoria c, long cantidadProductos) {
        return new CategoriaResponse(c.getId(), c.getNombre(), c.getDescripcion(), c.getIcono(), c.getTile(),
                cantidadProductos);
    }
}
