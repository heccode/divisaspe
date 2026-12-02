package pe.edu.utp.divisas.precios;

import java.math.BigDecimal;

public record TasaOfrecida(BigDecimal compra, BigDecimal venta, BigDecimal margenCompraPct, BigDecimal margenVentaPct) {
}
