package cl.kiltro.productos.service;

import cl.kiltro.productos.dto.CategoriaRequest;
import cl.kiltro.productos.dto.CategoriaResponse;
import cl.kiltro.productos.exception.RecursoNoEncontradoException;
import cl.kiltro.productos.exception.ReglaNegocioException;
import cl.kiltro.productos.model.Categoria;
import cl.kiltro.productos.repository.CategoriaRepository;
import cl.kiltro.productos.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Reglas de negocio de las categorías:
 * - el nombre es único (sin distinguir mayúsculas);
 * - no se puede eliminar una categoría que todavía tiene productos.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoriaService {

    // Mismos valores por defecto que usa el frontend
    private static final String ICONO_POR_DEFECTO = "huellas";
    private static final String TILE_POR_DEFECTO = "#D9A441";

    private final CategoriaRepository categoriaRepo;
    private final ProductoRepository productoRepo;

    public List<CategoriaResponse> listar() {
        return categoriaRepo.findAllByOrderByIdAsc().stream()
                .map(c -> CategoriaResponse.from(c, productoRepo.countByCategoriaId(c.getId())))
                .toList();
    }

    public CategoriaResponse obtener(Long id) {
        Categoria c = buscar(id);
        return CategoriaResponse.from(c, productoRepo.countByCategoriaId(id));
    }

    @Transactional
    public CategoriaResponse crear(CategoriaRequest req) {
        validarNombreUnico(req.nombre(), null);
        Categoria c = new Categoria();
        copiar(req, c);
        return CategoriaResponse.from(categoriaRepo.save(c), 0);
    }

    @Transactional
    public CategoriaResponse actualizar(Long id, CategoriaRequest req) {
        Categoria c = buscar(id);
        validarNombreUnico(req.nombre(), id);
        copiar(req, c);
        return CategoriaResponse.from(c, productoRepo.countByCategoriaId(id));
    }

    @Transactional
    public void eliminar(Long id) {
        Categoria c = buscar(id);
        long productos = productoRepo.countByCategoriaId(id);
        if (productos > 0) {
            throw new ReglaNegocioException("No se puede eliminar la categoría \"" + c.getNombre()
                    + "\" porque tiene " + productos + " producto(s) asociados");
        }
        categoriaRepo.delete(c);
    }

    Categoria buscar(Long id) {
        return categoriaRepo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("La categoría " + id + " no existe"));
    }

    /** idActual es null al crear; al editar se excluye a sí misma para que pueda conservar su nombre. */
    private void validarNombreUnico(String nombre, Long idActual) {
        categoriaRepo.findByNombreIgnoreCase(nombre.trim())
                .filter(otra -> !otra.getId().equals(idActual))
                .ifPresent(otra -> {
                    throw new ReglaNegocioException("Ya existe la categoría " + otra.getNombre());
                });
    }

    private void copiar(CategoriaRequest req, Categoria c) {
        c.setNombre(req.nombre().trim());
        c.setDescripcion(req.descripcion().trim());
        c.setIcono(req.icono() == null || req.icono().isBlank() ? ICONO_POR_DEFECTO : req.icono().trim());
        c.setTile(req.tile() == null || req.tile().isBlank() ? TILE_POR_DEFECTO : req.tile());
    }
}
