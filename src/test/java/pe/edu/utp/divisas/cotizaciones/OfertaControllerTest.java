package pe.edu.utp.divisas.cotizaciones;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.utp.divisas.divisas.Moneda;
import pe.edu.utp.divisas.precios.LimiteOperacionException;
import pe.edu.utp.divisas.seguridad.SecurityConfig;

@WebMvcTest(CotizacionController.class)
@Import(SecurityConfig.class)
class OfertaControllerTest {

    private static final String CUERPO = "{\"monto\":100,\"monedaOrigen\":\"USD\",\"monedaDestino\":\"PEN\"}";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CotizacionService cotizacionService;

    @MockitoBean
    private OfertaService ofertaService;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void laOfertaEsPublicaYDevuelveTasaOficialYOfrecida() throws Exception {
        when(ofertaService.cotizar(any())).thenReturn(new OfertaResponse(new BigDecimal("100"), Moneda.USD, Moneda.PEN,
                new BigDecimal("3.468"), new BigDecimal("3.447"), new BigDecimal("0.60"), new BigDecimal("1.00"),
                new BigDecimal("341.25"), new BigDecimal("346.80"), new BigDecimal("5.55"), "BCRPData",
                LocalDate.of(2026, 12, 1), "PROVEEDOR", false, null, LocalDateTime.of(2026, 12, 2, 10, 0),
                OfertaResponse.MENSAJE));

        mockMvc.perform(post("/api/v1/cotizaciones/oferta").contentType(MediaType.APPLICATION_JSON).content(CUERPO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tasaOficial").value(3.468))
                .andExpect(jsonPath("$.tasaOfrecida").value(3.447))
                .andExpect(jsonPath("$.montoEstimado").value(341.25));
    }

    @Test
    void unMontoFueraDeLimitesDevuelve422() throws Exception {
        when(ofertaService.cotizar(any())).thenThrow(new LimiteOperacionException("El monto minimo por operacion es 10.00 USD."));

        mockMvc.perform(post("/api/v1/cotizaciones/oferta").contentType(MediaType.APPLICATION_JSON).content(CUERPO))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.codigo").value("MONTO_FUERA_DE_LIMITES"));
    }

    @Test
    void unRequestInvalidoDevuelve400() throws Exception {
        mockMvc.perform(post("/api/v1/cotizaciones/oferta").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"monto\":-5,\"monedaOrigen\":\"USD\",\"monedaDestino\":\"PEN\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void lasTasasOfrecidasSonPublicas() throws Exception {
        when(ofertaService.tasasOfrecidas()).thenReturn(new TasasOfrecidasResponse("BCRPData", LocalDate.of(2026, 12, 1),
                new BigDecimal("3.468"), new BigDecimal("3.476"), new BigDecimal("3.447"), new BigDecimal("3.497"),
                new BigDecimal("0.60"), new BigDecimal("0.60"), new BigDecimal("0.25"), List.of(), "PROVEEDOR",
                false, null, OfertaResponse.MENSAJE));

        mockMvc.perform(get("/api/v1/cotizaciones/tasas-ofrecidas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ofrecidaCompra").value(3.447));
    }
}
