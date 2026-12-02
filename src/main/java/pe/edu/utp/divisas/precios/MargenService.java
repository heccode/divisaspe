package pe.edu.utp.divisas.precios;

import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Service;
import pe.edu.utp.divisas.mercado.TipoCambio;

@Service
public class MargenService {

    private static final BigDecimal CIEN = BigDecimal.valueOf(100);
    private static final int ESCALA_TASA = 3;

    // La casa compra por debajo y vende por encima de la tasa oficial. Las tasas se cotizan con 3 decimales,
    // igual que las publicadas por el BCRP.
    public TasaOfrecida aplicar(TipoCambio oficial, PoliticaPrecios politica) {
        BigDecimal compra = oficial.compra()
                .multiply(BigDecimal.ONE.subtract(politica.getMargenCompraPct().divide(CIEN)))
                .setScale(ESCALA_TASA, RoundingMode.HALF_UP);
        BigDecimal venta = oficial.venta()
                .multiply(BigDecimal.ONE.add(politica.getMargenVentaPct().divide(CIEN)))
                .setScale(ESCALA_TASA, RoundingMode.HALF_UP);
        return new TasaOfrecida(compra, venta, politica.getMargenCompraPct(), politica.getMargenVentaPct());
    }
}
