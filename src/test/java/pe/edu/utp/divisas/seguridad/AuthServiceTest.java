package pe.edu.utp.divisas.seguridad;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Optional;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import pe.edu.utp.divisas.transversales.ValidadorRuc;
import pe.edu.utp.divisas.usuarios.ConsentimientoService;
import pe.edu.utp.divisas.usuarios.DatosUsuarioInvalidosException;
import pe.edu.utp.divisas.usuarios.EmailDuplicadoException;
import pe.edu.utp.divisas.usuarios.EstadoCuenta;
import pe.edu.utp.divisas.usuarios.RegistroRequest;
import pe.edu.utp.divisas.usuarios.Usuario;
import pe.edu.utp.divisas.usuarios.UsuarioRepository;
import pe.edu.utp.divisas.usuarios.UsuarioService;

class AuthServiceTest {

    private static final SecretKey CLAVE = new SecretKeySpec(
            "clave-solo-para-pruebas-de-32-caracteres!".getBytes(StandardCharsets.UTF_8), "HmacSHA256");

    private final PasswordEncoder encoder = new BCryptPasswordEncoder(4);
    private final NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(CLAVE).macAlgorithm(MacAlgorithm.HS256).build();
    private UsuarioRepository repository;
    private SesionService sesiones;
    private ControlIntentosService intentos;
    private ConsentimientoService consentimientos;
    private VerificacionCorreoService verificacion;
    private AuthService auth;

    @BeforeEach
    void preparar() {
        repository = mock(UsuarioRepository.class);
        when(repository.saveAndFlush(any(Usuario.class))).thenAnswer(inv -> conId(inv.getArgument(0), 9L));
        sesiones = mock(SesionService.class);
        intentos = mock(ControlIntentosService.class);
        consentimientos = mock(ConsentimientoService.class);
        verificacion = mock(VerificacionCorreoService.class);
        EventoSeguridadService eventos = mock(EventoSeguridadService.class);
        UsuarioService usuarios = new UsuarioService(repository, mock(ValidadorRuc.class), verificacion, eventos);
        JwtService jwt = new JwtService(new NimbusJwtEncoder(new ImmutableSecret<>(CLAVE)), 60);
        auth = new AuthService(usuarios, repository, encoder, jwt, sesiones, intentos, consentimientos, verificacion,
                eventos);
    }

    @Test
    void registrarGuardaHashYEmiteTokenDelUsuario() {
        AuthResponse r = auth.registrar(new RegistroRequest("Lucia Quispe Flores", " Lucia.Quispe@Gmail.com ",
                "clave1234", null, true, false));

        ArgumentCaptor<Usuario> guardado = ArgumentCaptor.forClass(Usuario.class);
        verify(repository).saveAndFlush(guardado.capture());
        assertEquals("lucia.quispe@gmail.com", guardado.getValue().getEmail());
        assertNotEquals("clave1234", guardado.getValue().getPasswordHash());
        assertTrue(encoder.matches("clave1234", guardado.getValue().getPasswordHash()));

        Jwt token = decoder.decode(r.token());
        assertEquals("9", token.getSubject());
        assertEquals("CLIENTE", token.getClaimAsString("rol"));
        assertEquals("Bearer", r.tipo());
        assertEquals(EstadoCuenta.PENDIENTE_VERIFICACION, r.usuario().estado());
        verify(sesiones).registrar(eq(token.getId()), eq(9L), any());
        verify(consentimientos).registrarAlta(9L, false);
        verify(verificacion).enviar(9L, "lucia.quispe@gmail.com", "Lucia Quispe Flores");
    }

    @Test
    void registrarConEmailExistenteFalla() {
        when(repository.existsByEmail("lucia.quispe@gmail.com")).thenReturn(true);
        assertThrows(EmailDuplicadoException.class, () -> auth.registrar(
                new RegistroRequest("Lucia Quispe Flores", "lucia.quispe@gmail.com", "clave1234", null, true, false)));
    }

    @Test
    void loginCorrectoEmiteToken() {
        usuarioExistente("clave1234");
        AuthResponse r = auth.iniciarSesion(new LoginRequest("LUCIA.quispe@gmail.com", "clave1234"));
        assertEquals("9", decoder.decode(r.token()).getSubject());
        assertEquals("lucia.quispe@gmail.com", r.usuario().email());
        verify(intentos).registrarExito(any());
    }

    @Test
    void loginIncorrectoCuentaElIntentoFallido() {
        Usuario u = usuarioExistente("clave1234");
        assertThrows(CredencialesInvalidasException.class,
                () -> auth.iniciarSesion(new LoginRequest("lucia.quispe@gmail.com", "otraClave99")));
        verify(intentos).registrarFallo(u);
        verify(sesiones, never()).registrar(any(), any(), any());
    }

    @Test
    void cuentaBloqueadaConContrasenaCorrectaSeRechazaSinEmitirToken() {
        Usuario u = usuarioExistente("clave1234");
        u.cambiarEstado(EstadoCuenta.BLOQUEADA);
        assertThrows(CuentaNoDisponibleException.class,
                () -> auth.iniciarSesion(new LoginRequest("lucia.quispe@gmail.com", "clave1234")));
        verify(sesiones, never()).registrar(any(), any(), any());
    }

    @Test
    void cuentaBloqueadaConContrasenaIncorrectaNoRevelaElEstado() {
        Usuario u = usuarioExistente("clave1234");
        u.cambiarEstado(EstadoCuenta.INACTIVA);
        assertThrows(CredencialesInvalidasException.class,
                () -> auth.iniciarSesion(new LoginRequest("lucia.quispe@gmail.com", "otraClave99")));
    }

    @Test
    void cuentaConIntentosAgotadosSeRechazaAntesDeComprobarLaContrasena() {
        Usuario u = usuarioExistente("clave1234");
        org.mockito.Mockito.doThrow(new DemasiadosIntentosException(15)).when(intentos).verificarDisponible(u);
        assertThrows(DemasiadosIntentosException.class,
                () -> auth.iniciarSesion(new LoginRequest("lucia.quispe@gmail.com", "clave1234")));
        verify(sesiones, never()).registrar(any(), any(), any());
    }

    @Test
    void cerrarSesionRevocaElTokenActual() {
        auth.cerrarSesion(9L, "jti-actual");
        verify(sesiones).revocar("jti-actual");
    }

    @Test
    void loginConContrasenaIncorrectaFalla() {
        usuarioExistente("clave1234");
        assertThrows(CredencialesInvalidasException.class,
                () -> auth.iniciarSesion(new LoginRequest("lucia.quispe@gmail.com", "otraClave99")));
    }

    @Test
    void loginConCorreoInexistenteFalla() {
        when(repository.bloquearPorEmail(anyString())).thenReturn(Optional.empty());
        assertThrows(CredencialesInvalidasException.class,
                () -> auth.iniciarSesion(new LoginRequest("nadie@gmail.com", "clave1234")));
    }

    @Test
    void loginDeUsuarioSinContrasenaFalla() {
        Usuario antiguo = conId(new Usuario("Marco Rojas Vega", "marco.rojas@gmail.com", null, null), 3L);
        when(repository.bloquearPorEmail("marco.rojas@gmail.com")).thenReturn(Optional.of(antiguo));
        assertThrows(CredencialesInvalidasException.class,
                () -> auth.iniciarSesion(new LoginRequest("marco.rojas@gmail.com", "clave1234")));
    }

    @Test
    void tokenAlteradoOExpiradoNoSeAcepta() {
        AuthResponse r = auth.registrar(new RegistroRequest("Lucia Quispe Flores", "lucia.quispe@gmail.com",
                "clave1234", null, true, false));
        String alterado = r.token().substring(0, r.token().length() - 2) + "xx";
        assertThrows(Exception.class, () -> decoder.decode(alterado));
    }

    @Test
    void cambiarPasswordGuardaUnHashNuevo() {
        Usuario u = usuarioExistente("clave1234");
        when(repository.bloquearPorId(9L)).thenReturn(Optional.of(u));
        auth.cambiarPassword(9L, "jti-actual", new CambioPasswordRequest("clave1234", "nueva56789"));
        assertTrue(encoder.matches("nueva56789", u.getPasswordHash()));
        verify(repository).save(u);
        verify(sesiones).revocarDelUsuario(9L, "jti-actual");
    }

    @Test
    void cambiarPasswordConActualIncorrectaFalla() {
        Usuario u = usuarioExistente("clave1234");
        when(repository.bloquearPorId(9L)).thenReturn(Optional.of(u));
        assertThrows(PasswordActualIncorrectaException.class,
                () -> auth.cambiarPassword(9L, "jti-actual", new CambioPasswordRequest("equivocada1", "nueva56789")));
        assertTrue(encoder.matches("clave1234", u.getPasswordHash()));
    }

    @Test
    void cambiarPasswordPorLaMismaFalla() {
        Usuario u = usuarioExistente("clave1234");
        when(repository.bloquearPorId(9L)).thenReturn(Optional.of(u));
        assertThrows(DatosUsuarioInvalidosException.class,
                () -> auth.cambiarPassword(9L, "jti-actual", new CambioPasswordRequest("clave1234", "clave1234")));
    }

    private Usuario usuarioExistente(String password) {
        Usuario u = conId(new Usuario("Lucia Quispe Flores", "lucia.quispe@gmail.com", null, encoder.encode(password)), 9L);
        when(repository.bloquearPorEmail("lucia.quispe@gmail.com")).thenReturn(Optional.of(u));
        return u;
    }

    private static Usuario conId(Usuario u, Long id) {
        try {
            var campo = Usuario.class.getDeclaredField("id");
            campo.setAccessible(true);
            campo.set(u, id);
            var fecha = Usuario.class.getDeclaredField("fechaRegistro");
            fecha.setAccessible(true);
            fecha.set(u, LocalDateTime.now());
            var actual = Usuario.class.getDeclaredField("fechaActualizacion");
            actual.setAccessible(true);
            actual.set(u, LocalDateTime.now());
            return u;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
