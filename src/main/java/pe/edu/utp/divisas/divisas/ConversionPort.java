package pe.edu.utp.divisas.divisas;

import java.math.BigDecimal;
import pe.edu.utp.divisas.mercado.TipoCambio;

public interface ConversionPort {

    ResultadoConversion convertir(BigDecimal monto, Moneda origen, Moneda destino, TipoCambio tipoCambio);
}
