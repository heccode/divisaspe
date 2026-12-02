package pe.edu.utp.divisas.usuarios;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.divisas.seguridad.EventoSeguridadService;

@Service
public class ConsentimientoService {

    static final String VERSION_TEXTO = "2026-12";

    private final ConsentimientoRepository consentimientos;
    private final UsuarioService usuarios;
    private final EventoSeguridadService eventos;

    public ConsentimientoService(ConsentimientoRepository consentimientos, UsuarioService usuarios,
                                 EventoSeguridadService eventos) {
        this.consentimientos = consentimientos;
        this.usuarios = usuarios;
        this.eventos = eventos;
    }

    @Transactional
    public void registrarAlta(Long usuarioId, boolean aceptaComunicaciones) {
        consentimientos.save(new Consentimiento(usuarioId, TipoConsentimiento.TERMINOS_Y_CONDICIONES, true, VERSION_TEXTO));
        consentimientos.save(new Consentimiento(usuarioId, TipoConsentimiento.POLITICA_PRIVACIDAD, true, VERSION_TEXTO));
        consentimientos.save(new Consentimiento(usuarioId, TipoConsentimiento.COMUNICACIONES_COMERCIALES,
                aceptaComunicaciones, VERSION_TEXTO));
    }

    @Transactional(readOnly = true)
    public List<ConsentimientoResponse> listar(Long usuarioId) {
        usuarios.verificarExiste(usuarioId);
        return vigentes(usuarioId);
    }

    // Cada cambio se guarda como un registro nuevo: el historial de lo aceptado y revocado se conserva.
    @Transactional
    public List<ConsentimientoResponse> actualizar(Long usuarioId, ConsentimientoRequest request) {
        usuarios.verificarExiste(usuarioId);
        TipoConsentimiento tipo = request.tipo();
        boolean otorgado = request.otorgado();
        if (!otorgado && tipo.obligatorio()) {
            throw new DatosUsuarioInvalidosException("Este consentimiento es obligatorio para usar DivisaPE.");
        }
        boolean actual = vigentes(usuarioId).stream().anyMatch(c -> c.tipo() == tipo && c.otorgado());
        if (actual != otorgado) {
            consentimientos.save(new Consentimiento(usuarioId, tipo, otorgado, VERSION_TEXTO));
            eventos.registrar("CONSENTIMIENTO_CAMBIADO", usuarioId, tipo + "=" + otorgado);
        }
        return vigentes(usuarioId);
    }

    private List<ConsentimientoResponse> vigentes(Long usuarioId) {
        Map<TipoConsentimiento, Consentimiento> ultimos = new EnumMap<>(TipoConsentimiento.class);
        for (Consentimiento c : consentimientos.findByUsuarioIdOrderByIdAsc(usuarioId)) {
            ultimos.put(c.getTipo(), c);
        }
        return Arrays.stream(TipoConsentimiento.values()).map(t -> {
            Consentimiento c = ultimos.get(t);
            return new ConsentimientoResponse(t, t.titulo(), t.obligatorio(), c != null && c.isOtorgado(),
                    c == null ? null : c.getVersionTexto(), c == null ? null : c.getFecha());
        }).toList();
    }
}
