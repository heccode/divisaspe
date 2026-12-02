package pe.edu.utp.divisas.mercado;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ConsultaTasasService {

    private static final int HUECO_MAX_DIARIA = 10;
    private static final int HUECO_MAX_TRIMESTRAL = 100;
    private static final String AVISO_SIN_ACTUALIZAR =
            "No se pudo actualizar desde el proveedor; se muestran los datos almacenados.";

    private final SincronizacionTasasService sincronizacion;
    private final HistorialTasasService historial;
    private final FrescuraTasasService frescura;

    public ConsultaTasasService(SincronizacionTasasService sincronizacion, HistorialTasasService historial,
                                FrescuraTasasService frescura) {
        this.sincronizacion = sincronizacion;
        this.historial = historial;
        this.frescura = frescura;
    }

    public HistorialTasasResponse historial(String fuenteTexto, LocalDate desde, LocalDate hasta) {
        FuenteTasa fuente = FuenteTasa.desdeTexto(fuenteTexto);
        RangoFechas rango = RangoFechas.normalizar(desde, hasta, frescura.hoy());
        boolean actualizado = asegurar(fuente, rango);
        List<TasaResponse> tasas = historial.consultar(fuente, rango).stream().map(TasaResponse::de).toList();
        return new HistorialTasasResponse(fuente.codigo(), fuente.nombre(), fuente.frecuencia().name(),
                rango.desde(), rango.hasta(), tasas.size(), actualizado, actualizado ? null : AVISO_SIN_ACTUALIZAR,
                tasas);
    }

    // Devuelve la tasa de la fecha; si ese dia la fuente no publica, la ultima publicada antes (exacta = false).
    public TasaPorFechaResponse porFecha(String fuenteTexto, LocalDate fecha) {
        FuenteTasa fuente = FuenteTasa.desdeTexto(fuenteTexto);
        if (fecha.isAfter(frescura.hoy())) {
            throw new RangoFechasInvalidoException("La fecha no puede ser futura.");
        }
        int hueco = fuente.frecuencia() == FuenteTasa.Frecuencia.DIARIA ? HUECO_MAX_DIARIA : HUECO_MAX_TRIMESTRAL;
        boolean actualizado = asegurar(fuente, new RangoFechas(fecha.minusDays(hueco), fecha));
        TasaOficial tasa = historial.ultimaHasta(fuente, fecha)
                .filter(t -> ChronoUnit.DAYS.between(t.fecha(), fecha) <= hueco)
                .orElseThrow(() -> new TasaNoEncontradaException(
                        "No hay una tasa de " + fuente.codigo() + " para el " + fecha + " ni en los dias previos."));
        return new TasaPorFechaResponse(fuente.codigo(), fuente.nombre(), fuente.frecuencia().name(), fecha,
                tasa.fecha().equals(fecha), actualizado, TasaResponse.de(tasa));
    }

    // Si el rango cabe en la ventana inicial se sincroniza esa ventana completa, para no repetir consultas pequenas.
    private boolean asegurar(FuenteTasa fuente, RangoFechas rango) {
        RangoFechas ventana = sincronizacion.ventanaInicial(fuente);
        return sincronizacion.asegurarCobertura(fuente, ventana.contiene(rango) ? ventana : rango);
    }
}
