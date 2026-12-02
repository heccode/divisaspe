package pe.edu.utp.divisas.precios;

import java.math.BigDecimal;
import org.springframework.stereotype.Service;
import pe.edu.utp.divisas.divisas.Moneda;

@Service
public class LimitesOperativosService {

    // Limites por operacion, sobre el monto en la moneda de origen.
    public void validar(Moneda origen, BigDecimal monto, PoliticaPrecios politica) {
        BigDecimal minimo = politica.limiteMinimo(origen);
        BigDecimal maximo = politica.limiteMaximo(origen);
        if (monto.compareTo(minimo) < 0) {
            throw new LimiteOperacionException(
                    "El monto minimo por operacion es " + minimo.toPlainString() + " " + origen + ".");
        }
        if (monto.compareTo(maximo) > 0) {
            throw new LimiteOperacionException(
                    "El monto maximo por operacion es " + maximo.toPlainString() + " " + origen + ".");
        }
    }
}
