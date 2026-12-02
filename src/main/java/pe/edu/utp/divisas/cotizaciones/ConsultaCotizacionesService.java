package pe.edu.utp.divisas.cotizaciones;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import pe.edu.utp.divisas.seguridad.AccesoDenegadoException;

// Consulta de cotizaciones. Una cotizacion abierta cuyo plazo ya paso se marca como expirada antes de devolverse.
@Service
public class ConsultaCotizacionesService {

    private static final int MAXIMO_LISTADO = 50;

    private final CotizacionRepository repositorio;
    private final Clock reloj;

    public ConsultaCotizacionesService(CotizacionRepository repositorio, Clock reloj) {
        this.repositorio = repositorio;
        this.reloj = reloj;
    }

    public Cotizacion obtenerPropia(String id, Long usuarioId) {
        Cotizacion cotizacion = repositorio.findById(id).orElseThrow(() -> new CotizacionNoEncontradaException(id));
        if (!cotizacion.getUsuarioId().equals(usuarioId)) {
            throw new AccesoDenegadoException();
        }
        LocalDateTime ahora = LocalDateTime.now(reloj);
        if (cotizacion.getEstado().abierta() && cotizacion.vencidaEn(ahora)) {
            repositorio.expirarVencidas(ahora);
            return repositorio.findById(id).orElseThrow(() -> new CotizacionNoEncontradaException(id));
        }
        return cotizacion;
    }

    public CotizacionDetalleResponse detalle(String id, Long usuarioId) {
        Cotizacion cotizacion = obtenerPropia(id, usuarioId);
        return CotizacionDetalleResponse.desde(cotizacion, LocalDateTime.now(reloj));
    }

    public List<CotizacionDetalleResponse> listar(Long usuarioId) {
        LocalDateTime ahora = LocalDateTime.now(reloj);
        repositorio.expirarVencidas(ahora);
        return repositorio.findByUsuarioIdOrderByFechaEmisionDesc(usuarioId, PageRequest.of(0, MAXIMO_LISTADO))
                .stream().map(c -> CotizacionDetalleResponse.desde(c, ahora)).toList();
    }
}
