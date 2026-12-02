package pe.edu.utp.divisas.divisas;

import java.math.BigDecimal;
import org.springframework.stereotype.Service;

@Service
public class ValidacionService {

    private final DivisaService divisaService;

    public ValidacionService(DivisaService divisaService) {
        this.divisaService = divisaService;
    }

    public void validarMonto(BigDecimal monto) {
        if (monto == null || monto.signum() <= 0) {
            throw new InvalidConversionException("El monto debe ser mayor que cero.");
        }
    }

    public void validarParMonedas(Moneda origen, Moneda destino) {
        if (origen == null || destino == null) {
            throw new InvalidConversionException("Moneda de origen y destino son obligatorias.");
        }
        divisaService.obtenerDivisa(origen.name());
        divisaService.obtenerDivisa(destino.name());
        if (origen == destino) {
            throw new InvalidConversionException("La moneda de origen y destino deben ser distintas.");
        }
    }
}
