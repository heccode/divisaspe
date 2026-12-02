package pe.edu.utp.divisas.cotizaciones;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Set;
import org.springframework.stereotype.Service;
import pe.edu.utp.divisas.transversales.AuditoriaService;

// Gestiona los cambios de estado: VIGENTE -> ACEPTADA -> CONSUMIDA, cancelacion y expiracion.
// Las condiciones monetarias nunca se tocan; cada transicion es una sola actualizacion condicionada en la base.
@Service
public class CicloVidaCotizacionService {

    private final CotizacionRepository repositorio;
    private final ConsultaCotizacionesService consulta;
    private final AuditoriaService auditoria;
    private final Clock reloj;

    public CicloVidaCotizacionService(CotizacionRepository repositorio, ConsultaCotizacionesService consulta,
                                      AuditoriaService auditoria, Clock reloj) {
        this.repositorio = repositorio;
        this.consulta = consulta;
        this.auditoria = auditoria;
        this.reloj = reloj;
    }

    public CotizacionDetalleResponse aceptar(String id, Long usuarioId) {
        Cotizacion c = transicionar(id, usuarioId, Set.of(EstadoCotizacion.VIGENTE), EstadoCotizacion.ACEPTADA,
                "aceptar", "COTIZACION_ACEPTADA");
        return CotizacionDetalleResponse.desde(c, LocalDateTime.now(reloj));
    }

    public CotizacionDetalleResponse cancelar(String id, Long usuarioId) {
        Cotizacion c = transicionar(id, usuarioId, Set.of(EstadoCotizacion.VIGENTE, EstadoCotizacion.ACEPTADA),
                EstadoCotizacion.CANCELADA, "cancelar", "COTIZACION_CANCELADA");
        return CotizacionDetalleResponse.desde(c, LocalDateTime.now(reloj));
    }

    // Lo usa la creacion de ordenes: solo una cotizacion aceptada y vigente se consume, una sola vez, y la orden
    // recibe las condiciones guardadas, sin recalcular.
    public CondicionesCotizacion consumir(String id, Long usuarioId) {
        return transicionar(id, usuarioId, Set.of(EstadoCotizacion.ACEPTADA), EstadoCotizacion.CONSUMIDA,
                "usar", "COTIZACION_CONSUMIDA").condiciones();
    }

    public int expirarVencidas() {
        int expiradas = repositorio.expirarVencidas(LocalDateTime.now(reloj));
        if (expiradas > 0) {
            auditoria.registrarEvento("COTIZACIONES_EXPIRADAS", null, "cantidad=" + expiradas);
        }
        return expiradas;
    }

    private Cotizacion transicionar(String id, Long usuarioId, Set<EstadoCotizacion> origen, EstadoCotizacion nuevo,
                                    String accion, String evento) {
        consulta.obtenerPropia(id, usuarioId);
        LocalDateTime ahora = LocalDateTime.now(reloj);
        int cambiadas = repositorio.transicionar(id, usuarioId, origen, nuevo, ahora);
        if (cambiadas == 0) {
            // Otro proceso la cambio, o su plazo acaba de vencer: se deja constancia y se explica el estado real.
            repositorio.expirarVencidas(ahora);
            Cotizacion actual = repositorio.findById(id).orElseThrow(() -> new CotizacionNoEncontradaException(id));
            throw new CotizacionNoUtilizableException(actual.getEstado(), accion);
        }
        auditoria.registrarEvento(evento, usuarioId, "cotizacionId=" + id);
        return repositorio.findById(id).orElseThrow(() -> new CotizacionNoEncontradaException(id));
    }
}
