package pe.edu.utp.divisas.usuarios;

import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.divisas.seguridad.ControlIntentosService;
import pe.edu.utp.divisas.seguridad.EventoSeguridadService;
import pe.edu.utp.divisas.seguridad.SesionService;

@Service
public class UsuarioAdminService {

    private static final int LIMITE_LISTADO = 100;

    private final UsuarioRepository repository;
    private final SesionService sesiones;
    private final ControlIntentosService intentos;
    private final EventoSeguridadService eventos;

    public UsuarioAdminService(UsuarioRepository repository, SesionService sesiones, ControlIntentosService intentos,
                               EventoSeguridadService eventos) {
        this.repository = repository;
        this.sesiones = sesiones;
        this.intentos = intentos;
        this.eventos = eventos;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar(EstadoCuenta estado, String texto) {
        String filtro = texto == null || texto.isBlank() ? null : texto.trim();
        return repository.buscar(estado, filtro, PageRequest.of(0, LIMITE_LISTADO)).stream()
                .map(UsuarioService::aRespuesta)
                .toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtener(Long id) {
        return UsuarioService.aRespuesta(buscar(id));
    }

    // PENDIENTE_VERIFICACION solo lo asigna el sistema; el administrador activa, bloquea o inactiva.
    @Transactional
    public UsuarioResponse cambiarEstado(Long adminId, Long usuarioId, CambioEstadoRequest request) {
        if (adminId.equals(usuarioId)) {
            throw new DatosUsuarioInvalidosException("No puedes cambiar el estado de tu propia cuenta.");
        }
        if (request.estado() == EstadoCuenta.PENDIENTE_VERIFICACION) {
            throw new DatosUsuarioInvalidosException("El estado pendiente de verificación lo asigna el sistema.");
        }
        Usuario usuario = repository.bloquearPorId(usuarioId)
                .orElseThrow(() -> new UsuarioNoEncontradoException(usuarioId));
        EstadoCuenta anterior = usuario.getEstado();
        usuario.cambiarEstado(request.estado());
        repository.save(usuario);
        if (request.estado() == EstadoCuenta.ACTIVA) {
            intentos.reiniciar(usuarioId);
        } else {
            sesiones.revocarDelUsuario(usuarioId, null);
        }
        String motivo = request.motivo() == null || request.motivo().isBlank() ? "sin motivo" : request.motivo().trim();
        eventos.registrar("ESTADO_CAMBIADO", usuarioId,
                anterior + " -> " + request.estado() + " por admin " + adminId + ": " + motivo);
        return UsuarioService.aRespuesta(usuario);
    }

    @Transactional
    public UsuarioResponse cambiarRol(Long adminId, Long usuarioId, CambioRolRequest request) {
        if (adminId.equals(usuarioId)) {
            throw new DatosUsuarioInvalidosException("No puedes cambiar tu propio rol.");
        }
        Usuario usuario = repository.bloquearPorId(usuarioId)
                .orElseThrow(() -> new UsuarioNoEncontradoException(usuarioId));
        Rol anterior = usuario.getRol();
        usuario.asignarRol(request.rol());
        repository.save(usuario);
        sesiones.revocarDelUsuario(usuarioId, null);
        eventos.registrar("ROL_CAMBIADO", usuarioId, anterior + " -> " + request.rol() + " por admin " + adminId);
        return UsuarioService.aRespuesta(usuario);
    }

    private Usuario buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new UsuarioNoEncontradoException(id));
    }
}
