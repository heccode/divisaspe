package pe.edu.utp.divisas.liquidacion;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.divisas.divisas.Moneda;
import pe.edu.utp.divisas.pagos.ResultadoSimulado;

// Pide el desembolso (simulado) y conserva su resultado, exitoso o rechazado.
@Service
public class LiquidacionService {

    private final DesembolsoRepository repositorio;
    private final ServicioDesembolsos servicio;
    private final Clock reloj;

    public LiquidacionService(DesembolsoRepository repositorio, ServicioDesembolsos servicio, Clock reloj) {
        this.repositorio = repositorio;
        this.servicio = servicio;
        this.reloj = reloj;
    }

    @Transactional
    public Desembolso desembolsar(String ordenId, Long usuarioId, BigDecimal importe, Moneda moneda, String destino,
                               ResultadoSimulado resultadoSimulado) {
        ResultadoDesembolso r = servicio.desembolsar(
                new SolicitudDesembolso(ordenId, importe, moneda, destino, resultadoSimulado));
        Desembolso desembolso = new Desembolso(UUID.randomUUID().toString(), ordenId, usuarioId, importe, moneda,
                destino, r.aprobado() ? EstadoDesembolso.EXITOSO : EstadoDesembolso.RECHAZADO, r.referencia(),
                r.aprobado() ? null : r.motivo(), LocalDateTime.now(reloj));
        try {
            return repositorio.saveAndFlush(desembolso);
        } catch (DataIntegrityViolationException e) {
            throw new DesembolsoDuplicadoException();
        }
    }

    @Transactional(readOnly = true)
    public Optional<DesembolsoResponse> ultimo(String ordenId) {
        return repositorio.findFirstByOrdenIdOrderByFechaDesc(ordenId).map(DesembolsoResponse::desde);
    }
}
