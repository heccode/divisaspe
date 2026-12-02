package pe.edu.utp.divisas.pagos;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Registra cada intento de pago: valida importe y moneda, consulta a la pasarela (simulada) y conserva el resultado.
@Service
public class PagosService {

    private final PagoRepository repositorio;
    private final PasarelaTransferencias pasarela;
    private final Clock reloj;

    public PagosService(PagoRepository repositorio, PasarelaTransferencias pasarela, Clock reloj) {
        this.repositorio = repositorio;
        this.pasarela = pasarela;
        this.reloj = reloj;
    }

    @Transactional
    public Pago registrar(SolicitudPago s) {
        LocalDateTime ahora = LocalDateTime.now(reloj);
        Pago pago;
        if (s.monedaInformada() != s.monedaEsperada()) {
            pago = rechazado(s, null, "La moneda transferida (" + s.monedaInformada() + ") no coincide con la de la orden ("
                    + s.monedaEsperada() + ").", ahora);
        } else if (s.importeInformado().compareTo(s.importeEsperado()) != 0) {
            pago = rechazado(s, null, "El importe transferido (" + s.importeInformado().toPlainString()
                    + ") no coincide con el de la orden (" + s.importeEsperado().toPlainString() + ").", ahora);
        } else {
            ResultadoTransferencia r = pasarela.confirmar(new SolicitudTransferencia(s.ordenId(),
                    s.referenciaInstruccion(), s.importeInformado(), s.monedaInformada(), s.resultadoSimulado()));
            pago = r.aprobada()
                    ? new Pago(UUID.randomUUID().toString(), s.ordenId(), s.usuarioId(), s.importeInformado(),
                            s.monedaInformada(), EstadoPago.CONFIRMADO, r.referencia(), s.referenciaInstruccion(), null, ahora)
                    : rechazado(s, r.referencia(), r.motivo(), ahora);
        }
        try {
            return repositorio.saveAndFlush(pago);
        } catch (DataIntegrityViolationException e) {
            throw new PagoDuplicadoException();
        }
    }

    @Transactional(readOnly = true)
    public List<PagoResponse> historial(String ordenId) {
        return repositorio.findByOrdenIdOrderByFechaDesc(ordenId).stream().map(PagoResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public Optional<Pago> confirmadoDe(String ordenId) {
        return repositorio.findByOrdenIdAndEstado(ordenId, EstadoPago.CONFIRMADO);
    }

    private Pago rechazado(SolicitudPago s, String referencia, String motivo, LocalDateTime ahora) {
        return new Pago(UUID.randomUUID().toString(), s.ordenId(), s.usuarioId(), s.importeInformado(),
                s.monedaInformada(), EstadoPago.RECHAZADO, referencia, s.referenciaInstruccion(), motivo, ahora);
    }
}
