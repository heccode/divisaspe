package pe.edu.utp.divisas.ordenes;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import pe.edu.utp.divisas.bancos.CuentaBancariaResponse;
import pe.edu.utp.divisas.bancos.CuentaBancariaService;
import pe.edu.utp.divisas.seguridad.AccesoDenegadoException;

// Consulta de ordenes. Una orden pendiente cuyo plazo de pago ya paso se marca como vencida antes de devolverse.
@Service
public class ConsultaOrdenesService {

    private static final int MAXIMO_LISTADO = 50;

    private final OrdenCambioRepository repositorio;
    private final CuentaBancariaService cuentas;
    private final Clock reloj;

    public ConsultaOrdenesService(OrdenCambioRepository repositorio, CuentaBancariaService cuentas, Clock reloj) {
        this.repositorio = repositorio;
        this.cuentas = cuentas;
        this.reloj = reloj;
    }

    public OrdenCambio obtenerPropia(String id, Long usuarioId) {
        OrdenCambio orden = repositorio.findById(id).orElseThrow(() -> new OrdenNoEncontradaException(id));
        if (!orden.getUsuarioId().equals(usuarioId)) {
            throw new AccesoDenegadoException();
        }
        LocalDateTime ahora = LocalDateTime.now(reloj);
        if (orden.getEstado() == EstadoOrden.PENDIENTE_PAGO && orden.pagoVencidoEn(ahora)) {
            repositorio.vencerPendientes(ahora);
            return repositorio.findById(id).orElseThrow(() -> new OrdenNoEncontradaException(id));
        }
        return orden;
    }

    OrdenCambio bloquearPropia(String id, Long usuarioId) {
        return repositorio.bloquearPropia(id, usuarioId).orElseGet(() -> obtenerPropia(id, usuarioId));
    }

    public OrdenResponse detalle(String id, Long usuarioId) {
        return respuesta(obtenerPropia(id, usuarioId));
    }

    public List<OrdenResponse> listar(Long usuarioId) {
        repositorio.vencerPendientes(LocalDateTime.now(reloj));
        List<OrdenCambio> ordenes = repositorio.findByUsuarioIdOrderByFechaCreacionDesc(usuarioId,
                PageRequest.of(0, MAXIMO_LISTADO));
        Set<Long> ids = new HashSet<>();
        ordenes.forEach(o -> {
            ids.add(o.getCuentaOrigenId());
            ids.add(o.getCuentaDestinoId());
        });
        Map<Long, CuentaBancariaResponse> porId = cuentas.porIds(ids);
        LocalDateTime ahora = LocalDateTime.now(reloj);
        return ordenes.stream().map(o -> OrdenResponse.desde(o, porId.get(o.getCuentaOrigenId()),
                porId.get(o.getCuentaDestinoId()), ahora)).toList();
    }

    public OrdenResponse respuesta(OrdenCambio orden) {
        Map<Long, CuentaBancariaResponse> porId = cuentas.porIds(
                List.of(orden.getCuentaOrigenId(), orden.getCuentaDestinoId()));
        return OrdenResponse.desde(orden, porId.get(orden.getCuentaOrigenId()),
                porId.get(orden.getCuentaDestinoId()), LocalDateTime.now(reloj));
    }
}
