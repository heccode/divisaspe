package pe.edu.utp.divisas.seguridad;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.http.ResponseEntity;
import org.springframework.http.CacheControl;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.utp.divisas.transversales.MensajeResponse;
import pe.edu.utp.divisas.usuarios.RegistroRequest;
import pe.edu.utp.divisas.usuarios.UsuarioResponse;
import pe.edu.utp.divisas.usuarios.UsuarioService;

@RestController
@Tag(name = "Resources")
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;
    private final UsuarioService usuarioService;
    private final RecuperacionAccesoService recuperacion;
    private final VerificacionCorreoService verificacion;

    public AuthController(AuthService authService, UsuarioService usuarioService,
                          RecuperacionAccesoService recuperacion, VerificacionCorreoService verificacion) {
        this.authService = authService;
        this.usuarioService = usuarioService;
        this.recuperacion = recuperacion;
        this.verificacion = verificacion;
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registra un usuario (RUC opcional) y devuelve su token de sesion")
    public AuthResponse registrar(@Valid @RequestBody RegistroRequest request) {
        return authService.registrar(request);
    }

    @PostMapping("/login")
    @Operation(summary = "Inicia sesion con correo y contrasena")
    public AuthResponse iniciarSesion(@Valid @RequestBody LoginRequest request) {
        return authService.iniciarSesion(request);
    }

    @GetMapping("/me")
    @Operation(summary = "Devuelve el usuario de la sesion actual")
    public UsuarioResponse yo(@AuthenticationPrincipal Jwt jwt) {
        return usuarioService.obtenerUsuario(SesionActual.usuarioId(jwt));
    }

    @PutMapping("/password")
    @Operation(summary = "Cambia la contrasena del usuario de la sesion")
    public MensajeResponse cambiarPassword(@Valid @RequestBody CambioPasswordRequest request,
                                           @AuthenticationPrincipal Jwt jwt) {
        authService.cambiarPassword(SesionActual.usuarioId(jwt), SesionActual.sesionId(jwt), request);
        return new MensajeResponse("Contrasena actualizada.");
    }

    @PostMapping("/logout")
    @Operation(summary = "Cierra la sesion actual e invalida su token")
    public MensajeResponse cerrarSesion(@AuthenticationPrincipal Jwt jwt) {
        authService.cerrarSesion(SesionActual.usuarioId(jwt), SesionActual.sesionId(jwt));
        return new MensajeResponse("Sesion cerrada.");
    }

    @PostMapping("/recuperacion/solicitar")
    @Operation(summary = "Envia un enlace de recuperacion de acceso; la respuesta es la misma exista o no el correo")
    public MensajeResponse solicitarRecuperacion(@Valid @RequestBody RecuperacionRequest request) {
        recuperacion.solicitar(request.email());
        return new MensajeResponse("Si el correo está registrado, te enviamos las instrucciones para recuperar el acceso.");
    }

    @PostMapping("/recuperacion/restablecer")
    @Operation(summary = "Define una contrasena nueva con el token de recuperacion (un solo uso)")
    public MensajeResponse restablecer(@Valid @RequestBody RestablecerPasswordRequest request) {
        recuperacion.restablecer(request.token(), request.passwordNueva());
        return new MensajeResponse("Contraseña restablecida. Ya puedes iniciar sesión.");
    }

    @PostMapping("/verificacion-correo/confirmar")
    @Operation(summary = "Confirma el correo con el token recibido (un solo uso)")
    public MensajeResponse confirmarCorreo(@Valid @RequestBody ConfirmarCorreoRequest request) {
        verificacion.confirmar(request.token());
        return new MensajeResponse("Correo verificado.");
    }

    @PostMapping("/verificacion-correo/reenviar")
    @Operation(summary = "Reenvia el enlace de verificacion al usuario de la sesion")
    public MensajeResponse reenviarVerificacion(@AuthenticationPrincipal Jwt jwt) {
        verificacion.reenviar(SesionActual.usuarioId(jwt));
        return new MensajeResponse("Se generó un nuevo enlace de verificación.");
    }

    @GetMapping("/verificacion-correo/mensaje-simulado")
    @Operation(summary = "Mensaje de verificacion retenido por el correo simulado para el usuario de la sesion (204 si no hay)")
    public ResponseEntity<CorreoSimuladoResponse> mensajeSimulado(@AuthenticationPrincipal Jwt jwt) {
        return verificacion.mensajeSimulado(SesionActual.usuarioId(jwt))
                .map(m -> ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(m))
                .orElseGet(() -> ResponseEntity.noContent().cacheControl(CacheControl.noStore()).build());
    }
}
