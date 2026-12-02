package pe.edu.utp.divisas.ordenes;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.divisas.usuarios.UsuarioService;

@Service
public class HistorialService {

    private final OperacionRepository operaciones;
    private final UsuarioService usuarios;

    public HistorialService(OperacionRepository operaciones, UsuarioService usuarios) {
        this.operaciones = operaciones;
        this.usuarios = usuarios;
    }

    @Transactional
    public OperacionResponse registrarOperacion(Long usuarioId, ConversionResponse c) {
        usuarios.verificarExiste(usuarioId);
        Operacion op = operaciones.save(new Operacion(usuarioId, c.montoOriginal(), c.monedaOrigen(),
                c.monedaDestino(), c.tipoCambioAplicado(), c.resultado(), c.fechaReferencia(), c.fuente()));
        return aRespuesta(op);
    }

    // Una orden completada deja una sola operacion en el historial.
    @Transactional
    public void registrarOrdenCompletada(OrdenCambio orden) {
        if (!operaciones.existsByOrdenId(orden.getId())) {
            operaciones.save(new Operacion(orden.getUsuarioId(), orden.getImporteOrigen(), orden.getMonedaOrigen(),
                    orden.getMonedaDestino(), orden.getTasaOfrecida(), orden.getImporteFinal(),
                    orden.getFechaReferencia(), orden.getFuente(), orden.getId()));
        }
    }

    @Transactional(readOnly = true)
    public List<OperacionResponse> consultarHistorial(Long usuarioId) {
        usuarios.verificarExiste(usuarioId);
        return operaciones.findByUsuarioIdOrderByFechaOperacionDescIdDesc(usuarioId).stream()
                .map(HistorialService::aRespuesta)
                .toList();
    }

    private static OperacionResponse aRespuesta(Operacion o) {
        return new OperacionResponse(o.getId(), o.getUsuarioId(), o.getMonto(), o.getMonedaOrigen(),
                o.getMonedaDestino(), o.getTipoCambioAplicado(), o.getResultado(), o.getFechaReferencia(),
                o.getFuente(), o.getFechaOperacion(), o.getOrdenId());
    }
}
