package pe.edu.utp.divisas.mercado;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

// Tasa publicada por una fuente. Las fuentes con compra y venta llenan ambas; las de tasa unica solo tasaUnica.
public record TasaOficial(FuenteTasa fuente, LocalDate fecha, BigDecimal compra, BigDecimal venta, BigDecimal tasaUnica) {

    public static TasaOficial deTipoCambio(TipoCambio tipoCambio) {
        return new TasaOficial(FuenteTasa.BCRP, tipoCambio.fechaReferencia(), tipoCambio.compra(),
                tipoCambio.venta(), null);
    }

    // Valor comparable entre fuentes: la tasa unica, o el punto medio entre compra y venta (calculado, no publicado).
    public BigDecimal referencia() {
        if (tasaUnica != null) {
            return tasaUnica;
        }
        return compra.add(venta).divide(BigDecimal.valueOf(2), 6, RoundingMode.HALF_UP);
    }
}
