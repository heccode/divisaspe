package pe.edu.utp.divisas.usuarios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pe.edu.utp.divisas.seguridad.EventoSeguridadService;

class ConsentimientoServiceTest {

    private ConsentimientoRepository repository;
    private ConsentimientoService service;

    @BeforeEach
    void preparar() {
        repository = mock(ConsentimientoRepository.class);
        service = new ConsentimientoService(repository, mock(UsuarioService.class), mock(EventoSeguridadService.class));
    }

    @Test
    void sinRegistrosLosObligatoriosFiguranComoNoOtorgados() {
        when(repository.findByUsuarioIdOrderByIdAsc(9L)).thenReturn(List.of());
        List<ConsentimientoResponse> r = service.listar(9L);
        assertEquals(3, r.size());
        assertTrue(r.stream().noneMatch(ConsentimientoResponse::otorgado));
    }

    @Test
    void prevaleceElUltimoRegistroDeCadaTipo() {
        when(repository.findByUsuarioIdOrderByIdAsc(9L)).thenReturn(List.of(
                new Consentimiento(9L, TipoConsentimiento.COMUNICACIONES_COMERCIALES, true, "v1"),
                new Consentimiento(9L, TipoConsentimiento.COMUNICACIONES_COMERCIALES, false, "v1")));
        assertFalse(service.listar(9L).stream()
                .filter(c -> c.tipo() == TipoConsentimiento.COMUNICACIONES_COMERCIALES).findFirst().orElseThrow().otorgado());
    }

    @Test
    void noSePuedeRevocarUnConsentimientoObligatorio() {
        assertThrows(DatosUsuarioInvalidosException.class, () -> service.actualizar(9L,
                new ConsentimientoRequest(TipoConsentimiento.TERMINOS_Y_CONDICIONES, false)));
        verify(repository, never()).save(any());
    }

    @Test
    void otorgarUnOpcionalGuardaUnRegistroNuevo() {
        when(repository.findByUsuarioIdOrderByIdAsc(9L)).thenReturn(List.of());
        service.actualizar(9L, new ConsentimientoRequest(TipoConsentimiento.COMUNICACIONES_COMERCIALES, true));
        verify(repository).save(any(Consentimiento.class));
    }

    @Test
    void repetirElMismoEstadoNoDuplicaRegistros() {
        when(repository.findByUsuarioIdOrderByIdAsc(9L)).thenReturn(List.of(
                new Consentimiento(9L, TipoConsentimiento.COMUNICACIONES_COMERCIALES, true, "v1")));
        service.actualizar(9L, new ConsentimientoRequest(TipoConsentimiento.COMUNICACIONES_COMERCIALES, true));
        verify(repository, never()).save(any());
    }
}
