package pe.edu.utp.divisas.mercado;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TasaVigenteResponse(String fuente, String nombreFuente, String frecuencia, boolean disponible,
                                  LocalDate fechaReferencia, BigDecimal compra, BigDecimal venta,
                                  BigDecimal tasaUnica, BigDecimal referencia, String origen, long antiguedadDias,
                                  boolean desactualizada, int umbralDesactualizadoDias, String aviso) {

    public static TasaVigenteResponse de(TasaVigente v, int umbralDias) {
        FuenteTasa f = v.fuente();
        TasaOficial t = v.tasa();
        return new TasaVigenteResponse(f.codigo(), f.nombre(), f.frecuencia().name(), v.disponible(),
                t == null ? null : t.fecha(), t == null ? null : t.compra(), t == null ? null : t.venta(),
                t == null ? null : t.tasaUnica(), t == null ? null : t.referencia(), v.origen().name(),
                v.antiguedadDias(), v.desactualizada(), umbralDias, v.aviso());
    }
}
