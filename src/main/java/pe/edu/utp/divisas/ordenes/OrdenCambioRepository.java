package pe.edu.utp.divisas.ordenes;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface OrdenCambioRepository extends JpaRepository<OrdenCambio, String> {

    List<OrdenCambio> findByUsuarioIdOrderByFechaCreacionDesc(Long usuarioId, Pageable pagina);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from OrdenCambio o where o.id = :id and o.usuarioId = :usuarioId")
    Optional<OrdenCambio> bloquearPropia(@Param("id") String id, @Param("usuarioId") Long usuarioId);

    // Transicion atomica: solo prospera desde un estado de origen valido y, si la orden espera el pago, antes de su plazo.
    @Transactional
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update OrdenCambio o set o.estado = :nuevo, o.fechaCambioEstado = :ahora "
            + "where o.id = :id and o.usuarioId = :usuarioId and o.estado in :origen "
            + "and (o.estado <> 'PENDIENTE_PAGO' or o.fechaVencimientoPago > :ahora)")
    int transicionar(@Param("id") String id, @Param("usuarioId") Long usuarioId,
                     @Param("origen") Collection<EstadoOrden> origen, @Param("nuevo") EstadoOrden nuevo,
                     @Param("ahora") LocalDateTime ahora);

    @Transactional
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update OrdenCambio o set o.estado = 'VENCIDA', o.fechaCambioEstado = :ahora "
            + "where o.estado = 'PENDIENTE_PAGO' and o.fechaVencimientoPago <= :ahora")
    int vencerPendientes(@Param("ahora") LocalDateTime ahora);
}
