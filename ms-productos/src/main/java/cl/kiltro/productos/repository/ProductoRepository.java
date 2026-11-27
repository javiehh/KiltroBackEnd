package cl.kiltro.productos.repository;

import cl.kiltro.productos.model.Producto;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    Optional<Producto> findByCodigoIgnoreCase(String codigo);

    long countByCategoriaId(Long categoriaId);

    List<Producto> findByDescuentoGreaterThanOrderByIdAsc(Integer descuento);

    @Query("""
            SELECT p FROM Producto p
            WHERE (:categoriaId IS NULL OR p.categoria.id = :categoriaId)
              AND (:texto IS NULL
                   OR LOWER(p.nombre) LIKE LOWER(CONCAT('%', :texto, '%'))
                   OR LOWER(p.codigo) LIKE LOWER(CONCAT('%', :texto, '%')))
            ORDER BY p.id
            """)
    List<Producto> buscar(@Param("categoriaId") Long categoriaId, @Param("texto") String texto);

    @Query("SELECT p FROM Producto p WHERE p.stock <= p.stockCritico ORDER BY p.stock ASC, p.id ASC")
    List<Producto> findCriticos();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Producto p WHERE p.id = :id")
    Optional<Producto> buscarParaActualizar(@Param("id") Long id);
}
