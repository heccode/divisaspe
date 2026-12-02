package pe.edu.utp.divisas.seguridad;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.divisas.transversales.AuditoriaService;

@Service
public class EventoSeguridadService {

    private final EventoSeguridadRepository eventos;
    private final AuditoriaService auditoria;

    public EventoSeguridadService(EventoSeguridadRepository eventos, AuditoriaService auditoria) {
        this.eventos = eventos;
        this.auditoria = auditoria;
    }

    // Transaccion propia: el evento de un intento rechazado debe conservarse aunque la operacion se revierta.
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrar(String tipo, Long usuarioId, String detalle) {
        eventos.save(new EventoSeguridad(tipo, usuarioId, detalle));
        auditoria.registrarEvento(tipo, usuarioId, detalle);
    }

    @Transactional(readOnly = true)
    public List<EventoSeguridadResponse> recientes(Long usuarioId) {
        return eventos.findTop50ByUsuarioIdOrderByFechaDescIdDesc(usuarioId).stream()
                .map(e -> new EventoSeguridadResponse(e.getId(), e.getTipo(), e.getDetalle(), e.getFecha()))
                .toList();
    }
}
