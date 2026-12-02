package pe.edu.utp.divisas.mercado;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

@Service
public class SincronizacionTasasService {

    private static final Logger log = LoggerFactory.getLogger(SincronizacionTasasService.class);
    private static final int MAX_VENTANAS = 50;
    private static final int DIAS_HISTORIA_ESTABLE = 7;
    private static final long ESPERA_TRAS_FALLO_SEGUNDOS = 60;

    public record ResultadoSincronizacion(FuenteTasa fuente, RangoFechas rango, int obtenidas, int cambios) {
    }

    private record Ventana(FuenteTasa fuente, RangoFechas rango, Instant obtenidaEn) {
    }

    private final ProveedorTasasExternas proveedor;
    private final HistorialTasasService historial;
    private final FrescuraTasasService frescura;
    private final MercadoProperties propiedades;
    private final Clock reloj;
    private final List<Ventana> ventanas = new ArrayList<>();
    private final Map<FuenteTasa, Instant> ultimosFallos = new EnumMap<>(FuenteTasa.class);

    public SincronizacionTasasService(ProveedorTasasExternas proveedor, HistorialTasasService historial,
                                      FrescuraTasasService frescura, MercadoProperties propiedades, Clock reloj) {
        this.proveedor = proveedor;
        this.historial = historial;
        this.frescura = frescura;
        this.propiedades = propiedades;
        this.reloj = reloj;
    }

    @EventListener(ApplicationReadyEvent.class)
    void alIniciar() {
        if (!propiedades.sincronizacion().alIniciar()) {
            return;
        }
        // En segundo plano: el arranque no debe depender de que los proveedores respondan.
        CompletableFuture.runAsync(() -> {
            for (FuenteTasa fuente : FuenteTasa.values()) {
                try {
                    sincronizar(fuente, ventanaInicial(fuente));
                } catch (RuntimeException e) {
                    log.warn("Sincronizacion inicial de {} omitida: {}", fuente.codigo(), e.getMessage());
                }
            }
        });
    }

    public RangoFechas ventanaInicial(FuenteTasa fuente) {
        LocalDate hoy = frescura.hoy();
        int dias = fuente == FuenteTasa.BCRP
                ? propiedades.sincronizacion().ventanaBcrpDias() : propiedades.sincronizacion().ventanaTesoroDias();
        return new RangoFechas(hoy.minusDays(dias), hoy);
    }

    // Consulta al proveedor (via Camel) y guarda el resultado. Propaga ProveedorNoDisponibleException.
    public synchronized ResultadoSincronizacion sincronizar(FuenteTasa fuente, RangoFechas rango) {
        List<TasaOficial> tasas = proveedor.consultarSerie(fuente, rango);
        int cambios = historial.guardar(tasas);
        registrarVentana(fuente, rango);
        ultimosFallos.remove(fuente);
        log.info("Sincronizadas {} tasas de {} ({} a {}), {} nuevas o corregidas", tasas.size(), fuente.codigo(),
                rango.desde(), rango.hasta(), cambios);
        return new ResultadoSincronizacion(fuente, rango, tasas.size(), cambios);
    }

    // Garantiza que el historial local cubra el rango. Devuelve false si fue necesario consultar al
    // proveedor y este no respondio (se seguira sirviendo lo almacenado). Tras un fallo no se vuelve a
    // consultar durante un minuto, para que un proveedor caido no demore cada peticion.
    public synchronized boolean asegurarCobertura(FuenteTasa fuente, RangoFechas rango) {
        if (cubierto(fuente, rango)) {
            return true;
        }
        Instant ultimoFallo = ultimosFallos.get(fuente);
        if (ultimoFallo != null && reloj.instant().getEpochSecond() - ultimoFallo.getEpochSecond() < ESPERA_TRAS_FALLO_SEGUNDOS) {
            return false;
        }
        try {
            sincronizar(fuente, rango);
            return true;
        } catch (ProveedorNoDisponibleException e) {
            log.warn("No se pudo actualizar {}: {}", fuente.codigo(), e.getMessage());
            ultimosFallos.put(fuente, reloj.instant());
            return false;
        }
    }

    private boolean cubierto(FuenteTasa fuente, RangoFechas rango) {
        Instant ahora = reloj.instant();
        long ttlSegundos = propiedades.sincronizacion().ttlMinutos() * 60L;
        boolean historiaEstable = rango.hasta().isBefore(frescura.hoy().minusDays(DIAS_HISTORIA_ESTABLE));
        return ventanas.stream().anyMatch(v -> v.fuente() == fuente && v.rango().contiene(rango)
                && (historiaEstable || ahora.getEpochSecond() - v.obtenidaEn().getEpochSecond() < ttlSegundos));
    }

    private void registrarVentana(FuenteTasa fuente, RangoFechas rango) {
        ventanas.removeIf(v -> v.fuente() == fuente && rango.contiene(v.rango()));
        ventanas.add(new Ventana(fuente, rango, reloj.instant()));
        if (ventanas.size() > MAX_VENTANAS) {
            ventanas.remove(0);
        }
    }
}
