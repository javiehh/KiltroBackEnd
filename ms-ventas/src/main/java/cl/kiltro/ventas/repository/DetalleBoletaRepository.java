package cl.kiltro.ventas.repository;

import cl.kiltro.ventas.model.DetalleBoleta;
import cl.kiltro.ventas.model.EstadoBoleta;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DetalleBoletaRepository extends JpaRepository<DetalleBoleta, Long> {

    /** Productos más vendidos sin contar boletas anuladas. Cada fila es [nombre, unidades vendidas]. */
    @Query("""
            SELECT MAX(d.nombreProducto), SUM(d.cantidad)
            FROM DetalleBoleta d
            WHERE d.boleta.estado <> :excluido
            GROUP BY d.productoId
            ORDER BY SUM(d.cantidad) DESC
            """)
    List<Object[]> masVendidos(@Param("excluido") EstadoBoleta excluido, Pageable limite);
}
