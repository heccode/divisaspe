package pe.edu.utp.divisas.mercado;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "mercado")
public record MercadoProperties(@DefaultValue Frescura frescura, @DefaultValue Respaldo respaldo,
                                @DefaultValue Sincronizacion sincronizacion) {

    // Dias de antiguedad a partir de los cuales una tasa se marca como desactualizada.
    public record Frescura(@DefaultValue("4") int bcrpDias, @DefaultValue("140") int tesoroDias) {
    }

    // Dias maximos en que una tasa almacenada puede reemplazar a un proveedor caido.
    public record Respaldo(@DefaultValue("7") int bcrpDias, @DefaultValue("200") int tesoroDias) {
    }

    public record Sincronizacion(@DefaultValue("360") int ttlMinutos, @DefaultValue("400") int ventanaBcrpDias,
                                 @DefaultValue("1830") int ventanaTesoroDias, @DefaultValue("true") boolean alIniciar) {
    }
}
