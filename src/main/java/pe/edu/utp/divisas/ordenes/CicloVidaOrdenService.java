package pe.edu.utp.divisas.ordenes;

import java.time.Clock;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import pe.edu.utp.divisas.transversales.AuditoriaService;

// Unico lugar donde cambia el estado de una orden. Las transiciones validas las define EstadoOrden y cada cambio es
// una sola actualizacion condicionada en la base. El pago simulado y la liquidacion lo usan a traves de transicionar().
@Service
public class CicloVidaOrdenService {

    private final OrdenCambioRepository repositorio;
    private final ConsultaOrdenesService consulta;
    private final AuditoriaService auditoria;
    private final Clock reloj;

    public CicloVidaOrdenService(OrdenCambioRepository repositorio, ConsultaOrdenesService consulta,
                                 AuditoriaService auditoria, Clock reloj) {
        this.repositorio = repositorio;
        this.consulta = consulta;
        this.auditoria = auditoria;
        this.reloj = reloj;
    }

    public OrdenResponse cancelar(String id, Long usuarioId) {
        return consulta.respuesta(transicionar(id, usuarioId, EstadoOrden.CANCELADA, "cancelar"));
    }

    public OrdenCambio transicionar(String id, Long usuarioId, EstadoOrden nuevo, String accion) {
        consulta.obtenerPropia(id, usuarioId);
        LocalDateTime ahora = LocalDateTime.now(reloj);
        int cambiadas = repositorio.transicionar(id, usuarioId, nuevo.origenes(), nuevo, ahora);
        if (cambiadas == 0) {
            // Otro proceso la cambio, o su plazo acaba de vencer: se explica el estado real.
            repositorio.vencerPendientes(ahora);
            OrdenCambio actual = repositorio.findById(id).orElseThrow(() -> new OrdenNoEncontradaException(id));
            throw new OrdenEstadoInvalidoException(actual.getEstado(), accion);
        }
        auditoria.registrarEvento("ORDEN_" + nuevo, usuarioId, "ordenId=" + id);
        return repositorio.findById(id).orElseThrow(() -> new OrdenNoEncontradaException(id));
    }

    public int vencerPendientes() {
        int vencidas = repositorio.vencerPendientes(LocalDateTime.now(reloj));
        if (vencidas > 0) {
            auditoria.registrarEvento("ORDENES_VENCIDAS", null, "cantidad=" + vencidas);
        }
        return vencidas;
    }
}
