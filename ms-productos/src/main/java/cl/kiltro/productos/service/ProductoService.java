package cl.kiltro.productos.service;

import cl.kiltro.productos.dto.ProductoRequest;
import cl.kiltro.productos.dto.ProductoResponse;
import cl.kiltro.productos.exception.RecursoNoEncontradoException;
import cl.kiltro.productos.exception.ReglaNegocioException;
import cl.kiltro.productos.model.Categoria;
import cl.kiltro.productos.model.Media;
import cl.kiltro.productos.model.Producto;
import cl.kiltro.productos.repository.CategoriaRepository;
import cl.kiltro.productos.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

/**
 * Reglas de negocio de los productos:
 * - el código es único (PER-001 y per-001 cuentan como el mismo);
 * - la categoría debe existir;
 * - el descuento es un porcentaje de 0 a 90 (se valida en ProductoRequest).
 *
 * No se bloquea eliminar un producto con ventas: ese historial vive en ms-ventas, que
 * guarda una copia del nombre y del precio de cada compra, así que las boletas no se pierden.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductoService {

    private final ProductoRepository productoRepo;
    private final CategoriaRepository categoriaRepo;

    /** Catálogo completo, o filtrado por categoría y/o texto (nombre o código). */
    public List<ProductoResponse> listar(Long categoriaId, String texto) {
        String filtro = (texto == null || texto.isBlank()) ? null : texto.trim();
        return productoRepo.buscar(categoriaId, filtro).stream().map(ProductoResponse::from).toList();
    }

    public ProductoResponse obtener(Long id) {
        return ProductoResponse.from(buscar(id));
    }

    public List<ProductoResponse> ofertas() {
        return productoRepo.findByDescuentoGreaterThanOrderByIdAsc(0).stream().map(ProductoResponse::from).toList();
    }

    public List<ProductoResponse> criticos() {
        return productoRepo.findCriticos().stream().map(ProductoResponse::from).toList();
    }

    @Transactional
    public ProductoResponse crear(ProductoRequest req) {
        validarCodigoUnico(req.codigo(), null);
        Producto p = new Producto();
        copiar(req, p);
        return ProductoResponse.from(productoRepo.save(p));
    }

    @Transactional
    public ProductoResponse actualizar(Long id, ProductoRequest req) {
        Producto p = buscar(id);
        validarCodigoUnico(req.codigo(), id);
        copiar(req, p);
        return ProductoResponse.from(p);
    }

    @Transactional
    public void eliminar(Long id) {
        productoRepo.delete(buscar(id));
    }

    Producto buscar(Long id) {
        return productoRepo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("El producto " + id + " no existe"));
    }

    private void validarCodigoUnico(String codigo, Long idActual) {
        productoRepo.findByCodigoIgnoreCase(codigo.trim())
                .filter(otro -> !otro.getId().equals(idActual))
                .ifPresent(otro -> {
                    throw new ReglaNegocioException("Ya existe un producto con el código " + otro.getCodigo());
                });
    }

    /** Pasa los datos validados del request a la entidad, dejándolos normalizados. */
    private void copiar(ProductoRequest req, Producto p) {
        Categoria categoria = categoriaRepo.findById(req.categoriaId())
                .orElseThrow(() -> new RecursoNoEncontradoException("La categoría " + req.categoriaId() + " no existe"));
        String nombre = req.nombre().trim();

        p.setCodigo(req.codigo().trim().toUpperCase(Locale.ROOT));
        p.setNombre(nombre);
        p.setDescripcion(req.descripcion() == null ? null : req.descripcion().trim());
        p.setPrecio(req.precio());
        p.setDescuento(req.descuento() == null ? 0 : req.descuento());
        p.setStock(req.stock());
        p.setStockCritico(req.stockCritico() == null ? 0 : req.stockCritico());
        p.setMedia(resolverMedia(req.imagenUrl(), nombre, p.getMedia()));
        p.setCategoria(categoria);
    }

    /**
     * Misma lógica que mediaDesdeFormulario() del frontend:
     * con URL -> foto; sin URL -> se conserva el ícono que ya tenía; si no tenía, ícono por defecto.
     */
    private Media resolverMedia(String imagenUrl, String nombre, Media actual) {
        if (imagenUrl != null && !imagenUrl.isBlank()) {
            return Media.builder().tipo("foto").url(imagenUrl.trim()).alt(nombre).build();
        }
        if (actual != null && "icono".equals(actual.getTipo())) {
            return actual;
        }
        return Media.builder().tipo("icono").icono("huellas").tile("#D9A441").build();
    }
}
