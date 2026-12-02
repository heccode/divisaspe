package pe.edu.utp.divisas.seguridad;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pe.edu.utp.divisas.usuarios.Usuario;
import pe.edu.utp.divisas.usuarios.UsuarioRepository;

class ControlIntentosServiceTest {

    private UsuarioRepository repository;
    private EventoSeguridadService eventos;
    private ControlIntentosService control;
    private Usuario usuario;

    @BeforeEach
    void preparar() throws ReflectiveOperationException {
        repository = mock(UsuarioRepository.class);
        eventos = mock(EventoSeguridadService.class);
        control = new ControlIntentosService(repository, eventos, 3, 15);
        usuario = new Usuario("Lucia Quispe Flores", "lucia.quispe@gmail.com", null, "hash");
        var id = Usuario.class.getDeclaredField("id");
        id.setAccessible(true);
        id.set(usuario, 9L);
    }

    @Test
    void bajoElLimiteSoloCuentaElFallo() {
        when(repository.intentosFallidos(9L)).thenReturn(2);
        control.registrarFallo(usuario);
        verify(repository).incrementarIntentos(9L);
        verify(repository, never()).bloquearHasta(any(), any());
    }

    @Test
    void alLlegarAlLimiteBloqueaTemporalmenteYRegistraElEvento() {
        when(repository.intentosFallidos(9L)).thenReturn(3);
        control.registrarFallo(usuario);
        verify(repository).bloquearHasta(eq(9L), any(LocalDateTime.class));
        verify(eventos).registrar(eq("CUENTA_BLOQUEADA_TEMPORAL"), eq(9L), any());
    }

    @Test
    void conBloqueoVigenteRechazaElIntento() throws ReflectiveOperationException {
        fijarBloqueo(LocalDateTime.now().plusMinutes(10));
        assertThrows(DemasiadosIntentosException.class, () -> control.verificarDisponible(usuario));
        verify(repository, never()).reiniciarIntentos(any());
    }

    @Test
    void conBloqueoVencidoReiniciaElContador() throws ReflectiveOperationException {
        fijarBloqueo(LocalDateTime.now().minusMinutes(1));
        control.verificarDisponible(usuario);
        verify(repository).reiniciarIntentos(9L);
    }

    private void fijarBloqueo(LocalDateTime hasta) throws ReflectiveOperationException {
        var campo = Usuario.class.getDeclaredField("bloqueadoHasta");
        campo.setAccessible(true);
        campo.set(usuario, hasta);
    }
}
