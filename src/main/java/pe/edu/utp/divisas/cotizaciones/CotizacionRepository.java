package pe.edu.utp.divisas.cotizaciones;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface CotizacionRepository extends JpaRepository<Cotizacion, String> {

    List<Cotizacion> findByUsuarioIdOrderByFechaEmisionDesc(Long usuarioId, Pageable pagina);

    // Transicion atomica: solo prospera si la cotizacion sigue en un estado de origen permitido y no ha vencido.
    // Dos intentos simultaneos (por ejemplo, dos ordenes con la misma cotizacion) no pueden ganar ambos.
    @Transactional
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Cotizacion c set c.estado = :nuevo, c.fechaCambioEstado = :ahora "
            + "where c.id = :id and c.usuarioId = :usuarioId and c.estado in :origen and c.fechaVencimiento > :ahora")
    int transicionar(@Param("id") String id, @Param("usuarioId") Long usuarioId,
                     @Param("origen") Collection<EstadoCotizacion> origen, @Param("nuevo") EstadoCotizacion nuevo,
                     @Param("ahora") LocalDateTime ahora);

    @Transactional
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Cotizacion c set c.estado = 'EXPIRADA', c.fechaCambioEstado = :ahora "
            + "where c.estado in ('VIGENTE', 'ACEPTADA') and c.fechaVencimiento <= :ahora")
    int expirarVencidas(@Param("ahora") LocalDateTime ahora);
}
