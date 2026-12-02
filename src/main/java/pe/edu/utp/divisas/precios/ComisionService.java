package pe.edu.utp.divisas.precios;

import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Service;
import pe.edu.utp.divisas.divisas.Moneda;

@Service
public class ComisionService {

    private static final BigDecimal CIEN = BigDecimal.valueOf(100);

    // Comision en la moneda de origen: el mayor entre el porcentaje del monto y la comision minima de esa moneda.
    // Si ambos valores son cero, no corresponde comision.
    public BigDecimal calcular(Moneda origen, BigDecimal monto, PoliticaPrecios politica) {
        BigDecimal porcentual = monto.multiply(politica.getComisionPct()).divide(CIEN, 2, RoundingMode.HALF_UP);
        BigDecimal minima = politica.comisionMinima(origen).setScale(2, RoundingMode.HALF_UP);
        return porcentual.max(minima);
    }
}
