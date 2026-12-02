package pe.edu.utp.divisas.seguridad;

import java.nio.charset.StandardCharsets;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.divisas.usuarios.ConsentimientoService;
import pe.edu.utp.divisas.usuarios.DatosUsuarioInvalidosException;
import pe.edu.utp.divisas.usuarios.EstadoCuenta;
import pe.edu.utp.divisas.usuarios.RegistroRequest;
import pe.edu.utp.divisas.usuarios.Usuario;
import pe.edu.utp.divisas.usuarios.UsuarioNoEncontradoException;
import pe.edu.utp.divisas.usuarios.UsuarioRepository;
import pe.edu.utp.divisas.usuarios.UsuarioResponse;
import pe.edu.utp.divisas.usuarios.UsuarioService;

@Service
public class AuthService {

    private static final String TIPO_TOKEN = "Bearer";

    private final UsuarioService usuarioService;
    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final SesionService sesiones;
    private final ControlIntentosService intentos;
    private final ConsentimientoService consentimientos;
    private final VerificacionCorreoService verificacionCorreo;
    private final EventoSeguridadService eventos;
    private final String hashFicticio;

    public AuthService(UsuarioService usuarioService, UsuarioRepository usuarios, PasswordEncoder passwordEncoder,
                       JwtService jwtService, SesionService sesiones, ControlIntentosService intentos,
                       ConsentimientoService consentimientos, VerificacionCorreoService verificacionCorreo,
                       EventoSeguridadService eventos) {
        this.usuarioService = usuarioService;
        this.usuarios = usuarios;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.sesiones = sesiones;
        this.intentos = intentos;
        this.consentimientos = consentimientos;
        this.verificacionCorreo = verificacionCorreo;
        this.eventos = eventos;
        this.hashFicticio = passwordEncoder.encode("sin-usuario");
    }

    @Transactional
    public AuthResponse registrar(RegistroRequest request) {
        UsuarioResponse usuario = usuarioService.registrarUsuario(request, passwordEncoder.encode(validarLongitudPassword(request.password())));
        consentimientos.registrarAlta(usuario.id(), Boolean.TRUE.equals(request.aceptaComunicaciones()));
        eventos.registrar("USUARIO_REGISTRADO", usuario.id(), "registro correcto");
        verificacionCorreo.enviar(usuario.id(), usuario.email(), usuario.nombre());
        return emitir(usuario);
    }

    @Transactional(noRollbackFor = CredencialesInvalidasException.class)
    public AuthResponse iniciarSesion(LoginRequest request) {
        Usuario usuario = usuarios.bloquearPorEmail(UsuarioService.normalizarEmail(request.email())).orElse(null);
        if (usuario != null) {
            intentos.verificarDisponible(usuario);
        }
        // Se compara siempre contra un hash para que el tiempo de respuesta no revele si el correo existe.
        String hash = usuario != null && usuario.getPasswordHash() != null ? usuario.getPasswordHash() : hashFicticio;
        boolean coincide = admitePassword(request.password()) && passwordEncoder.matches(request.password(), hash);
        if (usuario == null || usuario.getPasswordHash() == null || !coincide) {
            if (usuario != null) {
                intentos.registrarFallo(usuario);
            }
            eventos.registrar("LOGIN_FALLIDO", usuario != null ? usuario.getId() : null, "credenciales invalidas");
            throw new CredencialesInvalidasException();
        }
        // El estado solo se informa con la contrasena correcta, para no revelar cuentas a quien no las controla.
        if (usuario.getEstado() == EstadoCuenta.BLOQUEADA || usuario.getEstado() == EstadoCuenta.INACTIVA) {
            eventos.registrar("LOGIN_RECHAZADO", usuario.getId(), "cuenta " + usuario.getEstado());
            throw new CuentaNoDisponibleException(usuario.getEstado());
        }
        intentos.registrarExito(usuario);
        eventos.registrar("LOGIN_CORRECTO", usuario.getId(), "inicio de sesion");
        return emitir(UsuarioService.aRespuesta(usuario));
    }

    public void cerrarSesion(Long usuarioId, String sesionId) {
        sesiones.revocar(sesionId);
        eventos.registrar("LOGOUT", usuarioId, "sesion cerrada");
    }

    @Transactional
    public void cambiarPassword(Long usuarioId, String sesionActualId, CambioPasswordRequest request) {
        Usuario usuario = usuarios.bloquearPorId(usuarioId).orElseThrow(() -> new UsuarioNoEncontradoException(usuarioId));
        if (usuario.getPasswordHash() == null || !admitePassword(request.passwordActual())
                || !passwordEncoder.matches(request.passwordActual(), usuario.getPasswordHash())) {
            eventos.registrar("PASSWORD_CAMBIO_FALLIDO", usuarioId, "contrasena actual incorrecta");
            throw new PasswordActualIncorrectaException();
        }
        if (request.passwordActual().equals(request.passwordNueva())) {
            throw new DatosUsuarioInvalidosException("La contraseña nueva debe ser distinta de la actual.");
        }
        usuario.cambiarPasswordHash(passwordEncoder.encode(validarLongitudPassword(request.passwordNueva())));
        usuarios.save(usuario);
        sesiones.revocarDelUsuario(usuarioId, sesionActualId);
        eventos.registrar("PASSWORD_CAMBIADA", usuarioId, "contrasena actualizada; otras sesiones cerradas");
    }

    static String validarLongitudPassword(String password) {
        if (!admitePassword(password)) {
            throw new DatosUsuarioInvalidosException("La contraseña admite hasta 72 bytes en UTF-8.");
        }
        return password;
    }

    private static boolean admitePassword(String password) {
        return password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }

    private AuthResponse emitir(UsuarioResponse usuario) {
        JwtService.TokenEmitido t = jwtService.emitir(usuario.id(), usuario.rol());
        sesiones.registrar(t.id(), usuario.id(), t.expira());
        return new AuthResponse(t.token(), TIPO_TOKEN, t.expira(), usuario);
    }
}
