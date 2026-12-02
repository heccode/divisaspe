package pe.edu.utp.divisas.precios;

import java.math.BigDecimal;

final class PoliticaPreciosTestSupport {

    static ValoresPolitica valores() {
        return new ValoresPolitica(new BigDecimal("0.60"), new BigDecimal("0.60"), new BigDecimal("0.25"),
                new BigDecimal("1.00"), new BigDecimal("3.00"), new BigDecimal("10"), new BigDecimal("10000"),
                new BigDecimal("35"), new BigDecimal("35000"));
    }

    static PoliticaPrecios politica() {
        return new PoliticaPrecios(valores(), null);
    }

    private PoliticaPreciosTestSupport() {
    }
}
