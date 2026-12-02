package pe.edu.utp.divisas.pagos;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.divisas.divisas.Moneda;

// Instrucciones de pago ficticias: se generan una vez por orden y se conservan.
@Service
public class InstruccionesPagoService {

    private final InstruccionPagoRepository repositorio;
    private final ProveedorInstruccionesPago proveedor;
    private final Clock reloj;

    public InstruccionesPagoService(InstruccionPagoRepository repositorio, ProveedorInstruccionesPago proveedor,
                                    Clock reloj) {
        this.repositorio = repositorio;
        this.proveedor = proveedor;
        this.reloj = reloj;
    }

    @Transactional
    public InstruccionPagoResponse obtenerOGenerar(String ordenId, Long usuarioId, BigDecimal importe, Moneda moneda,
                                                   LocalDateTime vencimiento) {
        return InstruccionPagoResponse.desde(repositorio.findByOrdenId(ordenId).orElseGet(() ->
                repositorio.saveAndFlush(new InstruccionPago(UUID.randomUUID().toString(), ordenId, usuarioId,
                        proveedor.generar(ordenId, importe, moneda), importe, moneda, LocalDateTime.now(reloj),
                        vencimiento))));
    }

    @Transactional(readOnly = true)
    public Optional<InstruccionPagoResponse> consultar(String ordenId) {
        return repositorio.findByOrdenId(ordenId).map(InstruccionPagoResponse::desde);
    }

    @Transactional(readOnly = true)
    public Optional<String> referencia(String ordenId) {
        return repositorio.findByOrdenId(ordenId).map(InstruccionPago::getReferencia);
    }
}
