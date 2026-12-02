package pe.edu.utp.divisas.seguridad;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import pe.edu.utp.divisas.usuarios.Usuario;
import pe.edu.utp.divisas.usuarios.UsuarioRepository;

class TokenSeguridadServiceTest {

    private TokenSeguridadRepository repository;
    private TokenSeguridadService service;

    @BeforeEach
    void preparar() {
        repository = mock(TokenSeguridadRepository.class);
        UsuarioRepository usuarios = mock(UsuarioRepository.class);
        when(usuarios.bloquearPorId(9L)).thenReturn(Optional.of(mock(Usuario.class)));
        service = new TokenSeguridadService(repository, usuarios);
    }

    @Test
    void guardaSoloElHashYInvalidaLosPendientes() {
        String valor = service.emitir(9L, TipoToken.RECUPERACION_ACCESO, Duration.ofMinutes(30));

        ArgumentCaptor<TokenSeguridad> guardado = ArgumentCaptor.forClass(TokenSeguridad.class);
        verify(repository).invalidarPendientes(eq(9L), eq(TipoToken.RECUPERACION_ACCESO), any());
        verify(repository).save(guardado.capture());
        assertTrue(valor.length() >= 43);
        assertNotEquals(valor, guardado.getValue().getUsuarioId().toString());
        verify(repository).save(any(TokenSeguridad.class));
    }

    @Test
    void dosTokensEmitidosSonDistintos() {
        assertNotEquals(service.emitir(9L, TipoToken.VERIFICACION_CORREO, Duration.ofHours(1)),
                service.emitir(9L, TipoToken.VERIFICACION_CORREO, Duration.ofHours(1)));
    }

    @Test
    void consumirDevuelveElUsuarioCuandoElTokenEsValido() {
        when(repository.consumir(anyString(), eq(TipoToken.VERIFICACION_CORREO), any(LocalDateTime.class))).thenReturn(1);
        when(repository.findByHashToken(anyString())).thenReturn(Optional.of(
                new TokenSeguridad(9L, TipoToken.VERIFICACION_CORREO, "h", LocalDateTime.now(), LocalDateTime.now().plusHours(1))));
        assertEquals(9L, service.consumir("token-recibido", TipoToken.VERIFICACION_CORREO));
    }

    @Test
    void tokenVencidoUsadoODesconocidoSeRechazaConElMismoError() {
        when(repository.findByHashToken(TokenSeguridadService.hash("cualquiera"))).thenReturn(Optional.of(
                new TokenSeguridad(9L, TipoToken.RECUPERACION_ACCESO, "h", LocalDateTime.now(), LocalDateTime.now())));
        when(repository.consumir(anyString(), any(), any())).thenReturn(0);
        assertThrows(TokenInvalidoException.class, () -> service.consumir("desconocido", TipoToken.RECUPERACION_ACCESO));
        assertThrows(TokenInvalidoException.class, () -> service.consumir("cualquiera", TipoToken.RECUPERACION_ACCESO));
        assertThrows(TokenInvalidoException.class, () -> service.consumir("  ", TipoToken.RECUPERACION_ACCESO));
        assertThrows(TokenInvalidoException.class, () -> service.consumir(null, TipoToken.RECUPERACION_ACCESO));
    }

    @Test
    void elHashEsSha256EnHexadecimal() {
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", TokenSeguridadService.hash("abc"));
    }
}
