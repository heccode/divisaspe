package pe.edu.utp.divisas.mercado;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public record RangoFechas(LocalDate desde, LocalDate hasta) {

    public static final int MAX_DIAS = 1830;

    public RangoFechas {
        if (desde == null || hasta == null || desde.isAfter(hasta)) {
            throw new RangoFechasInvalidoException("El rango de fechas no es valido: 'desde' debe ser anterior o igual a 'hasta'.");
        }
    }

    // Completa los extremos que faltan (hasta = hoy, desde = 30 dias antes) y limita 'hasta' a hoy.
    public static RangoFechas normalizar(LocalDate desde, LocalDate hasta, LocalDate hoy) {
        LocalDate fin = hasta == null || hasta.isAfter(hoy) ? hoy : hasta;
        LocalDate inicio = desde == null ? fin.minusDays(30) : desde;
        RangoFechas rango = new RangoFechas(inicio, fin);
        if (rango.dias() > MAX_DIAS) {
            throw new RangoFechasInvalidoException("El rango maximo es de " + MAX_DIAS + " dias.");
        }
        return rango;
    }

    public long dias() {
        return ChronoUnit.DAYS.between(desde, hasta);
    }

    public boolean contiene(RangoFechas otro) {
        return !desde.isAfter(otro.desde) && !hasta.isBefore(otro.hasta);
    }
}
