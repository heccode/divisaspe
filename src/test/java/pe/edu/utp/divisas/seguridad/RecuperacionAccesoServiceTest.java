package pe.edu.utp.divisas.seguridad;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import pe.edu.utp.divisas.transversales.CanalCorreo;
import pe.edu.utp.divisas.usuarios.EstadoCuenta;
import pe.edu.utp.divisas.usuarios.Usuario;
import pe.edu.utp.divisas.usuarios.UsuarioRepository;

class RecuperacionAccesoServiceTest {

    private final PasswordEncoder encoder = new BCryptPasswordEncoder(4);
    private TokenSeguridadService tokens;
    private UsuarioRepository usuarios;
    private SesionService sesiones;
    private ControlIntentosService intentos;
    private CanalCorreo correo;
    private EventoSeguridadService eventos;
    private RecuperacionAccesoService service;
    private Usuario usuario;

    @BeforeEach
    void preparar() throws ReflectiveOperationException {
        tokens = mock(TokenSeguridadService.class);
        usuarios = mock(UsuarioRepository.class);
        sesiones = mock(SesionService.class);
        intentos = mock(ControlIntentosService.class);
        correo = mock(CanalCorreo.class);
        eventos = mock(EventoSeguridadService.class);
        service = new RecuperacionAccesoService(tokens, usuarios, encoder, sesiones, intentos, correo, eventos, 30,
                "http://localhost:5500/");
        usuario = new Usuario("Lucia Quispe Flores", "lucia.quispe@gmail.com", null, encoder.encode("clave1234"));
        var id = Usuario.class.getDeclaredField("id");
        id.setAccessible(true);
        id.set(usuario, 9L);
        when(usuarios.bloquearPorEmail("lucia.quispe@gmail.com")).thenReturn(Optional.of(usuario));
        when(usuarios.findById(9L)).thenReturn(Optional.of(usuario));
    }

    @Test
    void solicitarEnviaElEnlaceConElTokenSoloEnElCorreo() {
        when(tokens.emitir(eq(9L), eq(TipoToken.RECUPERACION_ACCESO), any(Duration.class))).thenReturn("token-secreto-123");
        service.solicitar(" Lucia.Quispe@Gmail.com ");

        ArgumentCaptor<String> cuerpo = ArgumentCaptor.forClass(String.class);
        verify(correo).enviar(eq("lucia.quispe@gmail.com"), anyString(), cuerpo.capture());
        assertTrue(cuerpo.getValue().contains("http://localhost:5500/restablecer?token=token-secreto-123"));
        ArgumentCaptor<String> detalle = ArgumentCaptor.forClass(String.class);
        verify(eventos).registrar(eq("RECUPERACION_SOLICITADA"), eq(9L), detalle.capture());
        assertFalse(detalle.getValue().contains("token-secreto-123"));
    }

    @Test
    void correoInexistenteNoEnviaNadaNiFalla() {
        service.solicitar("nadie@gmail.com");
        verify(correo, never()).enviar(any(), any(), any());
        verify(tokens, never()).emitir(any(), any(), any());
    }

    @Test
    void cuentaBloqueadaPorAdministradorNoRecibeEnlace() {
        usuario.cambiarEstado(EstadoCuenta.BLOQUEADA);
        service.solicitar("lucia.quispe@gmail.com");
        verify(correo, never()).enviar(any(), any(), any());
    }

    @Test
    void unaSolicitudDentroDelEnfriamientoNoEnviaOtroCorreo() {
        when(tokens.segundosDeEspera(eq(9L), eq(TipoToken.RECUPERACION_ACCESO), any())).thenReturn(40L);
        service.solicitar("lucia.quispe@gmail.com");
        verify(correo, never()).enviar(any(), any(), any());
    }

    @Test
    void restablecerCambiaLaContrasenaVerificaElCorreoYCierraTodasLasSesiones() {
        when(tokens.consumir("token-valido", TipoToken.RECUPERACION_ACCESO)).thenReturn(9L);

        service.restablecer("token-valido", "nueva56789");

        assertTrue(encoder.matches("nueva56789", usuario.getPasswordHash()));
        assertEquals(EstadoCuenta.ACTIVA, usuario.getEstado());
        verify(usuarios).save(usuario);
        verify(intentos).reiniciar(9L);
        verify(sesiones).revocarDelUsuario(9L, null);
    }

    @Test
    void restablecerConTokenInvalidoNoTocaLaContrasena() {
        when(tokens.consumir("usado", TipoToken.RECUPERACION_ACCESO)).thenThrow(new TokenInvalidoException());
        assertThrows(TokenInvalidoException.class, () -> service.restablecer("usado", "nueva56789"));
        assertTrue(encoder.matches("clave1234", usuario.getPasswordHash()));
        verify(eventos).registrar(eq("RECUPERACION_TOKEN_INVALIDO"), eq(null), anyString());
    }
}
