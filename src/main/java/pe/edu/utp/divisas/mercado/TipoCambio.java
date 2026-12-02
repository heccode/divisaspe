package pe.edu.utp.divisas.mercado;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TipoCambio(LocalDate fechaReferencia, BigDecimal compra, BigDecimal venta, String fuente) {
}
