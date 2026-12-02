package pe.edu.utp.divisas.mercado;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ComparadorFuentesService {

    static final int DIAS_MAX_ENTRE_FECHAS = 5;
    static final String NOTA = "BCRPData publica compra y venta diarias (sistema bancario SBS); el Tesoro de EE. UU. "
            + "publica una tasa unica trimestral. Se compara la tasa del Tesoro con el punto medio de BCRPData "
            + "(calculado, no publicado) en la misma fecha o, si ese dia no hay dato, el dia habil anterior.";

    private final SincronizacionTasasService sincronizacion;
    private final HistorialTasasService historial;
    private final FrescuraTasasService frescura;

    public ComparadorFuentesService(SincronizacionTasasService sincronizacion, HistorialTasasService historial,
                                    FrescuraTasasService frescura) {
        this.sincronizacion = sincronizacion;
        this.historial = historial;
        this.frescura = frescura;
    }

    public ComparacionResponse comparar(LocalDate desde, LocalDate hasta) {
        LocalDate fin = hasta == null || hasta.isAfter(frescura.hoy()) ? frescura.hoy() : hasta;
        RangoFechas rango = RangoFechas.normalizar(desde == null ? fin.minusDays(365) : desde, fin, frescura.hoy());

        boolean tesoroOk = asegurar(FuenteTasa.TESORO_EEUU, rango);
        RangoFechas rangoBcrp = new RangoFechas(rango.desde().minusDays(DIAS_MAX_ENTRE_FECHAS + 2), rango.hasta());
        boolean bcrpOk = asegurar(FuenteTasa.BCRP, rangoBcrp);

        List<ComparacionResponse.Fila> filas = new ArrayList<>();
        for (TasaOficial tesoro : historial.consultar(FuenteTasa.TESORO_EEUU, rango)) {
            historial.ultimaHasta(FuenteTasa.BCRP, tesoro.fecha())
                    .filter(b -> ChronoUnit.DAYS.between(b.fecha(), tesoro.fecha()) <= DIAS_MAX_ENTRE_FECHAS)
                    .ifPresent(bcrp -> filas.add(fila(tesoro, bcrp)));
        }
        return new ComparacionResponse(rango.desde(), rango.hasta(), tesoroOk && bcrpOk, NOTA, filas);
    }

    static ComparacionResponse.Fila fila(TasaOficial tesoro, TasaOficial bcrp) {
        BigDecimal puntoMedio = bcrp.referencia();
        BigDecimal diferencia = tesoro.tasaUnica().subtract(puntoMedio).setScale(4, RoundingMode.HALF_UP);
        BigDecimal porcentual = diferencia.multiply(BigDecimal.valueOf(100))
                .divide(puntoMedio, 2, RoundingMode.HALF_UP);
        return new ComparacionResponse.Fila(tesoro.fecha(), tesoro.tasaUnica(), bcrp.fecha(), bcrp.compra(),
                bcrp.venta(), puntoMedio.setScale(4, RoundingMode.HALF_UP), diferencia, porcentual,
                tesoro.fecha().equals(bcrp.fecha()));
    }

    private boolean asegurar(FuenteTasa fuente, RangoFechas rango) {
        RangoFechas ventana = sincronizacion.ventanaInicial(fuente);
        return sincronizacion.asegurarCobertura(fuente, ventana.contiene(rango) ? ventana : rango);
    }
}
