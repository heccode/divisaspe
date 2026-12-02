package pe.edu.utp.divisas.seguridad;

import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.divisas.transversales.CanalCorreo;
import pe.edu.utp.divisas.usuarios.EstadoCuenta;
import pe.edu.utp.divisas.usuarios.Usuario;
import pe.edu.utp.divisas.usuarios.UsuarioRepository;
import pe.edu.utp.divisas.usuarios.UsuarioService;

@Service
public class RecuperacionAccesoService {

    private static final Duration ENFRIAMIENTO = Duration.ofSeconds(60);

    private final TokenSeguridadService tokens;
    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;
    private final SesionService sesiones;
    private final ControlIntentosService intentos;
    private final CanalCorreo correo;
    private final EventoSeguridadService eventos;
    private final Duration vigencia;
    private final String urlFrontend;

    public RecuperacionAccesoService(TokenSeguridadService tokens, UsuarioRepository usuarios,
                                     PasswordEncoder passwordEncoder, SesionService sesiones,
                                     ControlIntentosService intentos, CanalCorreo correo,
                                     EventoSeguridadService eventos,
                                     @Value("${seguridad.tokens.recuperacion-minutos}") long vigenciaMinutos,
                                     @Value("${seguridad.correo.url-frontend}") String urlFrontend) {
        this.tokens = tokens;
        this.usuarios = usuarios;
        this.passwordEncoder = passwordEncoder;
        this.sesiones = sesiones;
        this.intentos = intentos;
        this.correo = correo;
        this.eventos = eventos;
        this.vigencia = Duration.ofMinutes(vigenciaMinutos);
        this.urlFrontend = urlFrontend.replaceAll("/+$", "");
    }

    // La respuesta al cliente es la misma exista o no el correo; aqui solo se decide si se envia el enlace.
    @Transactional
    public void solicitar(String email) {
        Usuario usuario = usuarios.bloquearPorEmail(UsuarioService.normalizarEmail(email)).orElse(null);
        if (usuario == null) {
            eventos.registrar("RECUPERACION_SOLICITADA", null, "correo no registrado");
            return;
        }
        if (usuario.getEstado() == EstadoCuenta.BLOQUEADA || usuario.getEstado() == EstadoCuenta.INACTIVA) {
            eventos.registrar("RECUPERACION_RECHAZADA", usuario.getId(), "cuenta " + usuario.getEstado());
            return;
        }
        if (tokens.segundosDeEspera(usuario.getId(), TipoToken.RECUPERACION_ACCESO, ENFRIAMIENTO) > 0) {
            return;
        }
        String token = tokens.emitir(usuario.getId(), TipoToken.RECUPERACION_ACCESO, vigencia);
        correo.enviar(usuario.getEmail(), "Recupera el acceso a tu cuenta de DivisaPE",
                "Hola " + usuario.getNombre() + ",\n\nRecibimos una solicitud para restablecer tu contraseña. Usa este enlace "
                        + "(vale " + vigencia.toMinutes() + " minutos y solo se puede usar una vez):\n"
                        + urlFrontend + "/restablecer?token=" + token
                        + "\n\nSi no fuiste tú, ignora este mensaje: tu contraseña no cambiará.");
        eventos.registrar("RECUPERACION_SOLICITADA", usuario.getId(), "enlace de recuperacion enviado");
    }

    @Transactional
    public void restablecer(String token, String passwordNueva) {
        Long usuarioId;
        try {
            usuarioId = tokens.consumir(token, TipoToken.RECUPERACION_ACCESO);
        } catch (TokenInvalidoException e) {
            eventos.registrar("RECUPERACION_TOKEN_INVALIDO", null, "enlace invalido, vencido o ya usado");
            throw e;
        }
        Usuario usuario = usuarios.findById(usuarioId).orElseThrow(TokenInvalidoException::new);
        if (usuario.getEstado() == EstadoCuenta.BLOQUEADA || usuario.getEstado() == EstadoCuenta.INACTIVA) {
            throw new CuentaNoDisponibleException(usuario.getEstado());
        }
        usuario.cambiarPasswordHash(passwordEncoder.encode(AuthService.validarLongitudPassword(passwordNueva)));
        // Recibir el enlace demuestra que el titular controla el correo.
        usuario.verificarCorreo();
        usuarios.save(usuario);
        intentos.reiniciar(usuarioId);
        sesiones.revocarDelUsuario(usuarioId, null);
        eventos.registrar("RECUPERACION_COMPLETADA", usuarioId, "contrasena restablecida y sesiones cerradas");
    }
}
