package pe.edu.utp.divisas.integration.treasury;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.util.StreamUtils;
import org.springframework.web.client.RestClient;
import pe.edu.utp.divisas.mercado.FuenteTasa;
import pe.edu.utp.divisas.mercado.RangoFechas;
import pe.edu.utp.divisas.mercado.TasaOficial;

class TreasuryTasasAdapterTest {

    private final TreasuryProperties props = new TreasuryProperties("http://treasury.test/api", "Peru-Sol");
    private final RestClient.Builder builder = RestClient.builder();
    private final MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    private final TreasuryTasasAdapter adapter = new TreasuryTasasAdapter(builder, props, new ObjectMapper());

    private static String fixture(String nombre) throws IOException {
        return StreamUtils.copyToString(new ClassPathResource("treasury/" + nombre).getInputStream(),
                StandardCharsets.UTF_8);
    }

    @Test
    void normalizaTasasTrimestralesComoTasaUnica() throws IOException {
        List<TasaOficial> tasas = adapter.normalizar(fixture("respuesta-peru.json"));

        assertThat(tasas).hasSize(6);
        TasaOficial ultima = tasas.get(5);
        assertThat(ultima.fuente()).isEqualTo(FuenteTasa.TESORO_EEUU);
        assertThat(ultima.fecha()).isEqualTo(LocalDate.of(2026, 9, 30));
        assertThat(ultima.tasaUnica()).isEqualByComparingTo("3.44");
        assertThat(ultima.compra()).isNull();
        assertThat(ultima.venta()).isNull();
        assertThat(ultima.referencia()).isEqualByComparingTo("3.44");
    }

    @Test
    void descartaRegistrosNoProcesables() throws IOException {
        List<TasaOficial> tasas = adapter.normalizar(fixture("respuesta-con-registros-invalidos.json"));

        assertThat(tasas).hasSize(1);
        assertThat(tasas.get(0).fecha()).isEqualTo(LocalDate.of(2026, 6, 30));
    }

    @Test
    void rechazaUnaRespuestaSinArregloDeDatos() {
        assertThatThrownBy(() -> adapter.normalizar("{\"error\":\"Invalid Query Param\"}"))
                .isInstanceOf(TreasuryNoDisponibleException.class);
    }

    @Test
    void consultaElEndpointConFiltroDePaisYRango() throws IOException {
        server.expect(requestTo(containsString("/api/v1/accounting/od/rates_of_exchange")))
                .andExpect(requestTo(containsString("Peru-Sol")))
                .andExpect(requestTo(containsString("record_date:gte:2025-06-01")))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(fixture("respuesta-peru.json"), MediaType.APPLICATION_JSON));

        List<TasaOficial> tasas = adapter.obtenerSerie(
                new RangoFechas(LocalDate.of(2025, 6, 1), LocalDate.of(2026, 12, 2)));

        assertThat(tasas).hasSize(6);
        server.verify();
    }

    @Test
    void traduceUnErrorHttpAIndisponibilidadDelProveedor() {
        server.expect(requestTo(containsString("rates_of_exchange"))).andRespond(withServerError());

        assertThatThrownBy(() -> adapter.obtenerSerie(
                new RangoFechas(LocalDate.of(2025, 6, 1), LocalDate.of(2026, 12, 2))))
                .isInstanceOf(TreasuryNoDisponibleException.class);
    }
}
