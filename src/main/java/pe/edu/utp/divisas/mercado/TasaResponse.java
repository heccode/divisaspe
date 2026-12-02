package pe.edu.utp.divisas.mercado;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TasaResponse(LocalDate fecha, BigDecimal compra, BigDecimal venta, BigDecimal tasaUnica,
                           BigDecimal referencia) {

    public static TasaResponse de(TasaOficial t) {
        return new TasaResponse(t.fecha(), t.compra(), t.venta(), t.tasaUnica(), t.referencia());
    }
}
