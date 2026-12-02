package pe.edu.utp.divisas.comprobantes;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.divisas.seguridad.AccesoDenegadoException;

@Service
public class ComprobanteService {

    private final ComprobanteRepository repositorio;
    private final Clock reloj;

    public ComprobanteService(ComprobanteRepository repositorio, Clock reloj) {
        this.repositorio = repositorio;
        this.reloj = reloj;
    }

    // Una orden tiene un solo comprobante: si ya existe se devuelve el mismo.
    @Transactional
    public ComprobanteResponse emitir(DatosComprobante datos) {
        return repositorio.findByOrdenId(datos.ordenId())
                .map(ComprobanteResponse::desde)
                .orElseGet(() -> {
                    LocalDateTime ahora = LocalDateTime.now(reloj);
                    String numero = "CS-" + ahora.format(DateTimeFormatter.BASIC_ISO_DATE) + "-"
                            + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase(Locale.ROOT);
                    return ComprobanteResponse.desde(repositorio.saveAndFlush(
                            new Comprobante(UUID.randomUUID().toString(), numero, datos, ahora)));
                });
    }

    @Transactional(readOnly = true)
    public ComprobanteResponse deLaOrden(String ordenId, Long usuarioId) {
        Comprobante c = repositorio.findByOrdenId(ordenId).orElseThrow(ComprobanteNoEncontradoException::new);
        if (!c.getUsuarioId().equals(usuarioId)) {
            throw new AccesoDenegadoException();
        }
        return ComprobanteResponse.desde(c);
    }

    @Transactional(readOnly = true)
    public Optional<String> idDeLaOrden(String ordenId) {
        return repositorio.findByOrdenId(ordenId).map(Comprobante::getId);
    }
}
