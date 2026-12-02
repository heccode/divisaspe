package pe.edu.utp.divisas.usuarios;

import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.divisas.seguridad.EventoSeguridadService;
import pe.edu.utp.divisas.seguridad.VerificacionCorreoService;
import pe.edu.utp.divisas.transversales.ValidadorRuc;

@Service
public class UsuarioService {

    private final UsuarioRepository repository;
    private final ValidadorRuc validadorRuc;
    private final VerificacionCorreoService verificacionCorreo;
    private final EventoSeguridadService eventos;

    public UsuarioService(UsuarioRepository repository, ValidadorRuc validadorRuc,
                          VerificacionCorreoService verificacionCorreo, EventoSeguridadService eventos) {
        this.repository = repository;
        this.validadorRuc = validadorRuc;
        this.verificacionCorreo = verificacionCorreo;
        this.eventos = eventos;
    }

    @Transactional
    public UsuarioResponse registrarUsuario(RegistroRequest request, String passwordHash) {
        String email = normalizarEmail(request.email());
        String ruc = normalizarRuc(request.ruc());
        if (repository.existsByEmail(email)) {
            throw new EmailDuplicadoException(email);
        }
        try {
            return aRespuesta(repository.saveAndFlush(new Usuario(request.nombre().trim(), email, ruc, passwordHash)));
        } catch (DataIntegrityViolationException e) {
            throw new EmailDuplicadoException(email);
        }
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtenerUsuario(Long id) {
        return aRespuesta(buscar(id));
    }

    @Transactional
    public UsuarioResponse actualizarUsuario(Long id, UsuarioRequest request) {
        Usuario usuario = repository.bloquearPorId(id).orElseThrow(() -> new UsuarioNoEncontradoException(id));
        String email = normalizarEmail(request.email());
        String ruc = normalizarRuc(request.ruc());
        String apellidos = opcional(request.apellidos());
        String numeroDocumento = opcional(request.numeroDocumento());
        numeroDocumento = numeroDocumento == null ? null : numeroDocumento.toUpperCase(Locale.ROOT);
        validarDocumento(request.tipoDocumento(), numeroDocumento);
        if (repository.existsByEmailAndIdNot(email, id)) {
            throw new EmailDuplicadoException(email);
        }
        boolean correoNuevo = !email.equals(usuario.getEmail());
        usuario.actualizar(request.nombre().trim(), apellidos, numeroDocumento == null ? null : request.tipoDocumento(),
                numeroDocumento, ruc);
        if (correoNuevo) {
            usuario.cambiarCorreo(email);
        }
        Usuario guardado;
        try {
            guardado = repository.saveAndFlush(usuario);
        } catch (DataIntegrityViolationException e) {
            throw new EmailDuplicadoException(email);
        }
        if (correoNuevo) {
            eventos.registrar("CORREO_CAMBIADO", id, "el nuevo correo requiere verificacion");
            verificacionCorreo.cambioDeCorreo(id, guardado.getEmail(), guardado.getNombre());
        }
        return aRespuesta(guardado);
    }

    @Transactional(readOnly = true)
    public void verificarExiste(Long id) {
        if (id == null || !repository.existsById(id)) {
            throw new UsuarioNoEncontradoException(id);
        }
    }

    private Usuario buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new UsuarioNoEncontradoException(id));
    }

    public static String normalizarEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private static String opcional(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim().replaceAll("\\s+", " ");
    }

    private static void validarDocumento(TipoDocumento tipo, String numero) {
        if (tipo == null && numero == null) {
            return;
        }
        if (tipo == null || numero == null) {
            throw new DatosUsuarioInvalidosException("Indica el tipo y el número de documento.");
        }
        if (!tipo.admite(numero)) {
            throw new DatosUsuarioInvalidosException(tipo.mensajeFormato());
        }
    }

    private String normalizarRuc(String ruc) {
        if (ruc == null || ruc.isBlank()) {
            return null;
        }
        String limpio = ruc.trim();
        validadorRuc.validarRuc(limpio);
        return limpio;
    }

    public static UsuarioResponse aRespuesta(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getApellidos(), u.getTipoDocumento(),
                u.getNumeroDocumento(), u.getEmail(), u.getRuc(), u.getEstado(), u.getRol(), u.isCorreoVerificado(),
                u.getFechaRegistro(), u.getFechaActualizacion());
    }
}
