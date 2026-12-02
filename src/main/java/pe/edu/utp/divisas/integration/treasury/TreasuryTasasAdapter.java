package pe.edu.utp.divisas.integration.treasury;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import pe.edu.utp.divisas.mercado.FuenteTasa;
import pe.edu.utp.divisas.mercado.RangoFechas;
import pe.edu.utp.divisas.mercado.TasaOficial;

// Consume "Treasury Reporting Rates of Exchange" (API Fiscal Data del Departamento del Tesoro de EE. UU.):
// tasa oficial trimestral, en soles por dolar, usada por el gobierno estadounidense para sus reportes.
@Component
public class TreasuryTasasAdapter {

    private static final String RUTA = "/v1/accounting/od/rates_of_exchange";

    private static final Logger log = LoggerFactory.getLogger(TreasuryTasasAdapter.class);

    private final RestClient restClient;
    private final TreasuryProperties properties;
    private final ObjectMapper objectMapper;

    public TreasuryTasasAdapter(RestClient.Builder restClientBuilder, TreasuryProperties properties,
                                ObjectMapper objectMapper) {
        this.restClient = restClientBuilder.baseUrl(properties.baseUrl()).build();
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    public List<TasaOficial> obtenerSerie(RangoFechas rango) {
        log.info("Consultando Treasury Fiscal Data ({} a {})", rango.desde(), rango.hasta());
        String filtro = "country_currency_desc:eq:" + properties.monedaPais()
                + ",record_date:gte:" + rango.desde() + ",record_date:lte:" + rango.hasta();
        try {
            String cuerpo = restClient.get()
                    .uri(u -> u.path(RUTA)
                            .queryParam("fields", "record_date,exchange_rate")
                            .queryParam("filter", filtro)
                            .queryParam("sort", "record_date")
                            .queryParam("page[size]", "1000")
                            .build())
                    .retrieve()
                    .body(String.class);
            return normalizar(cuerpo);
        } catch (RestClientException e) {
            throw new TreasuryNoDisponibleException("No fue posible consultar Treasury Fiscal Data.", e);
        }
    }

    List<TasaOficial> normalizar(String json) {
        JsonNode datos;
        try {
            datos = json == null ? null : objectMapper.readTree(json).path("data");
        } catch (JsonProcessingException e) {
            throw new TreasuryNoDisponibleException("Treasury Fiscal Data devolvio un cuerpo que no es JSON valido.", e);
        }
        if (datos == null || !datos.isArray()) {
            throw new TreasuryNoDisponibleException("Treasury Fiscal Data devolvio una respuesta sin datos.");
        }
        List<TasaOficial> tasas = new ArrayList<>();
        for (JsonNode fila : datos) {
            BigDecimal valor = parsearNumero(fila.path("exchange_rate").asText());
            LocalDate fecha = parsearFecha(fila.path("record_date").asText());
            if (valor != null && fecha != null) {
                tasas.add(new TasaOficial(FuenteTasa.TESORO_EEUU, fecha, null, null, valor));
            } else {
                log.debug("Registro del Tesoro descartado (no procesable): {}", fila);
            }
        }
        tasas.sort(Comparator.comparing(TasaOficial::fecha));
        return tasas;
    }

    private static BigDecimal parsearNumero(String texto) {
        try {
            BigDecimal valor = new BigDecimal(texto.trim());
            return valor.signum() > 0 ? valor : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static LocalDate parsearFecha(String texto) {
        try {
            return LocalDate.parse(texto);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
