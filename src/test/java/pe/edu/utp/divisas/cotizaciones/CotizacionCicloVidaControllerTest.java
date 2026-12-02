package pe.edu.utp.divisas.cotizaciones;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.utp.divisas.seguridad.SecurityConfig;

@WebMvcTest(CotizacionCicloVidaController.class)
@Import(SecurityConfig.class)
class CotizacionCicloVidaControllerTest {

    private static final String ID = "c0ffee00-0000-4000-8000-000000000001";
    private static final String CUERPO = "{\"monto\":100,\"monedaOrigen\":\"USD\",\"monedaDestino\":\"PEN\"}";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GeneradorCotizacionService generador;

    @MockitoBean
    private ConsultaCotizacionesService consulta;

    @MockitoBean
    private CicloVidaCotizacionService cicloVida;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    private static CotizacionDetalleResponse detalle(EstadoCotizacion estado) {
        Cotizacion c = CotizacionTestSupport.cotizacion(ID, 5L, CotizacionTestSupport.EMISION.plusMinutes(5));
        org.springframework.test.util.ReflectionTestUtils.setField(c, "estado", estado);
        return CotizacionDetalleResponse.desde(c, CotizacionTestSupport.EMISION);
    }

    @Test
    void emitirSinSesionDevuelve401() throws Exception {
        mockMvc.perform(post("/api/v1/cotizaciones").contentType(MediaType.APPLICATION_JSON).content(CUERPO))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(generador);
    }

    @Test
    void emitirDevuelve201ConElDesgloseYElUsuarioDeLaSesion() throws Exception {
        when(generador.generar(eq(5L), any())).thenReturn(detalle(EstadoCotizacion.VIGENTE));

        mockMvc.perform(post("/api/v1/cotizaciones").with(jwt().jwt(j -> j.subject("5")))
                        .contentType(MediaType.APPLICATION_JSON).content(CUERPO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(ID))
                .andExpect(jsonPath("$.estado").value("VIGENTE"))
                .andExpect(jsonPath("$.tasaOfrecida").value(3.447))
                .andExpect(jsonPath("$.importeFinal").value(341.25))
                .andExpect(jsonPath("$.segundosRestantes").value(300));
    }

    @Test
    void emitirConMontoInvalidoDevuelve400() throws Exception {
        mockMvc.perform(post("/api/v1/cotizaciones").with(jwt().jwt(j -> j.subject("5")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"monto\":0,\"monedaOrigen\":\"USD\",\"monedaDestino\":\"PEN\"}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(generador);
    }

    @Test
    void aceptarUnaCotizacionVencidaDevuelve409ConSuCodigo() throws Exception {
        when(cicloVida.aceptar(ID, 5L)).thenThrow(new CotizacionNoUtilizableException(EstadoCotizacion.EXPIRADA, "aceptar"));

        mockMvc.perform(post("/api/v1/cotizaciones/" + ID + "/aceptar").with(jwt().jwt(j -> j.subject("5"))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("COTIZACION_VENCIDA"));
    }

    @Test
    void consultarUnaCotizacionInexistenteDevuelve404() throws Exception {
        when(consulta.detalle(ID, 5L)).thenThrow(new CotizacionNoEncontradaException(ID));

        mockMvc.perform(get("/api/v1/cotizaciones/" + ID).with(jwt().jwt(j -> j.subject("5"))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("COTIZACION_NO_ENCONTRADA"));
    }

    @Test
    void elListadoDeOtroUsuarioDevuelve403() throws Exception {
        mockMvc.perform(get("/api/v1/usuarios/9/cotizaciones").with(jwt().jwt(j -> j.subject("5"))))
                .andExpect(status().isForbidden());
        verifyNoInteractions(consulta);
    }

    @Test
    void cancelarLlamaAlCicloDeVidaConElUsuarioDeLaSesion() throws Exception {
        when(cicloVida.cancelar(ID, 5L)).thenReturn(detalle(EstadoCotizacion.CANCELADA));

        mockMvc.perform(post("/api/v1/cotizaciones/" + ID + "/cancelar").with(jwt().jwt(j -> j.subject("5"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CANCELADA"));
        verify(cicloVida).cancelar(ID, 5L);
    }
}
