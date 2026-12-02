package pe.edu.utp.divisas.cotizaciones;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "cotizaciones")
public record CotizacionesProperties(@DefaultValue("300") int vigenciaSegundos,
                                     @DefaultValue("60") int barridoSegundos) {
}
