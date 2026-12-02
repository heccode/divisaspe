package pe.edu.utp.divisas.cotizaciones;

import java.time.LocalDateTime;
import org.springframework.stereotype.Service;

// Politica de vigencia: cuanto tiempo se respetan las condiciones de una cotizacion.
@Service
public class VigenciaCotizacionService {

    private final CotizacionesProperties propiedades;

    public VigenciaCotizacionService(CotizacionesProperties propiedades) {
        this.propiedades = propiedades;
    }

    public LocalDateTime vencimiento(LocalDateTime emision) {
        return emision.plusSeconds(propiedades.vigenciaSegundos());
    }
}
