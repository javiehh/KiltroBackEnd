package cl.kiltro.ventas.repository;

import cl.kiltro.ventas.model.Boleta;
import cl.kiltro.ventas.model.EstadoBoleta;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BoletaRepository extends JpaRepository<Boleta, Long> {

    // @EntityGraph trae los detalles en la misma consulta (evita una consulta extra por cada boleta)
    @EntityGraph(attributePaths = "detalles")
    List<Boleta> findAllByOrderByFechaDescIdDesc();

    @EntityGraph(attributePaths = "detalles")
    List<Boleta> findByUsuarioIdOrderByFechaDescIdDesc(Long usuarioId);

    /** Bloquea la boleta mientras dura la transacción: dos "anular" simultáneos no devuelven el stock dos veces. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM Boleta b WHERE b.id = :id")
    Optional<Boleta> buscarParaActualizar(@Param("id") Long id);

    long countByEstadoNot(EstadoBoleta estado);

    @Query("SELECT SUM(b.total) FROM Boleta b WHERE b.estado <> :excluido")
    Long sumarTotalExcluyendo(@Param("excluido") EstadoBoleta excluido);
}
