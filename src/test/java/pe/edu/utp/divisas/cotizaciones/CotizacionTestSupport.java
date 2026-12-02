package pe.edu.utp.divisas.cotizaciones;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import pe.edu.utp.divisas.divisas.ConversionService;
import pe.edu.utp.divisas.divisas.Moneda;
import pe.edu.utp.divisas.mercado.TipoCambio;
import pe.edu.utp.divisas.precios.ComisionService;
import pe.edu.utp.divisas.precios.MargenService;
import pe.edu.utp.divisas.precios.PoliticaPrecios;
import pe.edu.utp.divisas.precios.ValoresPolitica;

final class CotizacionTestSupport {

    static final LocalDateTime EMISION = LocalDateTime.of(2026, 12, 2, 10, 0, 0);

    static PoliticaPrecios politica(String margen) {
        return new PoliticaPrecios(new ValoresPolitica(new BigDecimal(margen), new BigDecimal(margen),
                new BigDecimal("0.25"), new BigDecimal("1.00"), new BigDecimal("3.00"), new BigDecimal("10"),
                new BigDecimal("10000"), new BigDecimal("35"), new BigDecimal("35000")), null);
    }

    static TipoCambio oficial() {
        return new TipoCambio(LocalDate.of(2026, 12, 1), new BigDecimal("3.468"), new BigDecimal("3.476"), "BCRPData");
    }

    static ReferenciaCambiaria referencia() {
        return new ReferenciaCambiaria(oficial(), "PROVEEDOR", false, null);
    }

    static CalculoCotizacionService calculo() {
        return new CalculoCotizacionService(new MargenService(), new ComisionService(), new ConversionService());
    }

    static Cotizacion cotizacion(String id, Long usuarioId, LocalDateTime vencimiento) {
        DesgloseCotizacion d = calculo().calcular(new BigDecimal("100.00"), Moneda.USD, Moneda.PEN, oficial(),
                politica("0.60"));
        return new Cotizacion(id, usuarioId, d, referencia(), EMISION, vencimiento);
    }

    private CotizacionTestSupport() {
    }
}
