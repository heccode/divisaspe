package pe.edu.utp.divisas.usuarios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pe.edu.utp.divisas.seguridad.ControlIntentosService;
import pe.edu.utp.divisas.seguridad.EventoSeguridadService;
import pe.edu.utp.divisas.seguridad.SesionService;

class UsuarioAdminServiceTest {

    private UsuarioRepository repository;
    private SesionService sesiones;
    private ControlIntentosService intentos;
    private UsuarioAdminService service;

    @BeforeEach
    void preparar() throws ReflectiveOperationException {
        repository = mock(UsuarioRepository.class);
        sesiones = mock(SesionService.class);
        intentos = mock(ControlIntentosService.class);
        service = new UsuarioAdminService(repository, sesiones, intentos, mock(EventoSeguridadService.class));
        Usuario u = new Usuario("Marco Rojas Vega", "marco.rojas@gmail.com", null, "hash");
        for (String campo : new String[] {"fechaRegistro", "fechaActualizacion"}) {
            var f = Usuario.class.getDeclaredField(campo);
            f.setAccessible(true);
            f.set(u, LocalDateTime.now());
        }
        u.cambiarEstado(EstadoCuenta.ACTIVA);
        when(repository.bloquearPorId(5L)).thenReturn(Optional.of(u));
    }

    @Test
    void bloquearUnaCuentaCierraSusSesiones() {
        UsuarioResponse r = service.cambiarEstado(1L, 5L, new CambioEstadoRequest(EstadoCuenta.BLOQUEADA, "fraude"));
        assertEquals(EstadoCuenta.BLOQUEADA, r.estado());
        verify(sesiones).revocarDelUsuario(5L, null);
    }

    @Test
    void activarUnaCuentaLimpiaLosIntentosFallidos() {
        service.cambiarEstado(1L, 5L, new CambioEstadoRequest(EstadoCuenta.ACTIVA, null));
        verify(intentos).reiniciar(5L);
        verify(sesiones, never()).revocarDelUsuario(any(), any());
    }

    @Test
    void elAdministradorNoPuedeCambiarSuPropioEstadoNiRol() {
        assertThrows(DatosUsuarioInvalidosException.class,
                () -> service.cambiarEstado(5L, 5L, new CambioEstadoRequest(EstadoCuenta.INACTIVA, null)));
        assertThrows(DatosUsuarioInvalidosException.class,
                () -> service.cambiarRol(5L, 5L, new CambioRolRequest(Rol.CLIENTE)));
    }

    @Test
    void elEstadoPendienteLoAsignaSoloElSistema() {
        assertThrows(DatosUsuarioInvalidosException.class,
                () -> service.cambiarEstado(1L, 5L, new CambioEstadoRequest(EstadoCuenta.PENDIENTE_VERIFICACION, null)));
    }

    @Test
    void cambiarElRolCierraLasSesionesDelUsuario() {
        UsuarioResponse r = service.cambiarRol(1L, 5L, new CambioRolRequest(Rol.ADMINISTRADOR));
        assertEquals(Rol.ADMINISTRADOR, r.rol());
        verify(sesiones).revocarDelUsuario(eq(5L), eq(null));
    }
}
