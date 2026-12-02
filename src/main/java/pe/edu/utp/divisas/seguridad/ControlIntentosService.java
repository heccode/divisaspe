package pe.edu.utp.divisas.seguridad;

import java.time.Duration;
import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.divisas.usuarios.Usuario;
import pe.edu.utp.divisas.usuarios.UsuarioRepository;

@Service
public class ControlIntentosService {

    private final UsuarioRepository usuarios;
    private final EventoSeguridadService eventos;
    private final int maximoIntentos;
    private final Duration duracionBloqueo;

    public ControlIntentosService(UsuarioRepository usuarios, EventoSeguridadService eventos,
                                  @Value("${seguridad.login.max-intentos}") int maximoIntentos,
                                  @Value("${seguridad.login.bloqueo-minutos}") long bloqueoMinutos) {
        this.usuarios = usuarios;
        this.eventos = eventos;
        this.maximoIntentos = maximoIntentos;
        this.duracionBloqueo = Duration.ofMinutes(bloqueoMinutos);
    }

    @Transactional
    public void verificarDisponible(Usuario usuario) {
        LocalDateTime hasta = usuario.getBloqueadoHasta();
        if (hasta == null) {
            return;
        }
        LocalDateTime ahora = LocalDateTime.now();
        if (hasta.isAfter(ahora)) {
            long minutos = Math.max(1, Duration.between(ahora, hasta).toMinutes() + 1);
            throw new DemasiadosIntentosException(minutos);
        }
        usuarios.reiniciarIntentos(usuario.getId());
        usuario.reiniciarIntentos();
    }

    // El contador se incrementa en la base de datos para que intentos simultaneos no se pierdan.
    @Transactional
    public void registrarFallo(Usuario usuario) {
        usuarios.incrementarIntentos(usuario.getId());
        int intentos = usuarios.intentosFallidos(usuario.getId());
        if (intentos >= maximoIntentos) {
            usuarios.bloquearHasta(usuario.getId(), LocalDateTime.now().plus(duracionBloqueo));
            eventos.registrar("CUENTA_BLOQUEADA_TEMPORAL", usuario.getId(),
                    "bloqueo de " + duracionBloqueo.toMinutes() + " minutos tras " + intentos + " intentos fallidos");
        }
    }

    @Transactional
    public void registrarExito(Usuario usuario) {
        if (usuario.getIntentosFallidos() > 0 || usuario.getBloqueadoHasta() != null) {
            usuarios.reiniciarIntentos(usuario.getId());
        }
    }

    @Transactional
    public void reiniciar(Long usuarioId) {
        usuarios.reiniciarIntentos(usuarioId);
    }
}
