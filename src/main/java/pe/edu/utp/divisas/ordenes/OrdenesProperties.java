package pe.edu.utp.divisas.ordenes;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "ordenes")
public record OrdenesProperties(@DefaultValue("30") int plazoPagoMinutos, @DefaultValue("60") int barridoSegundos) {
}
