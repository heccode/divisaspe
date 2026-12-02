package pe.edu.utp.divisas.mercado;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import pe.edu.utp.divisas.mercado.TasaVigente.Origen;

@Service
public class TasaOficialService {

    private static final Logger log = LoggerFactory.getLogger(TasaOficialService.class);
    private static final long ESPERA_TRAS_FALLO_SEGUNDOS = 30;

    private final TipoCambioProvider tipoCambioProvider;
    private final SincronizacionTasasService sincronizacion;
    private final HistorialTasasService historial;
    private final FrescuraTasasService frescura;
    private final Clock reloj;
    private final AtomicReference<Instant> ultimoFalloBcrp = new AtomicReference<>();

    public TasaOficialService(TipoCambioProvider tipoCambioProvider, SincronizacionTasasService sincronizacion,
                              HistorialTasasService historial, FrescuraTasasService frescura, Clock reloj) {
        this.reloj = reloj;
        this.tipoCambioProvider = tipoCambioProvider;
        this.sincronizacion = sincronizacion;
        this.historial = historial;
        this.frescura = frescura;
    }

    // Tasa mas reciente de la fuente. Si el proveedor no responde, usa la ultima tasa almacenada mientras
    // no supere la antiguedad maxima de respaldo; en caso contrario devuelve NO_DISPONIBLE.
    public TasaVigente vigente(FuenteTasa fuente) {
        return fuente == FuenteTasa.BCRP ? vigenteBcrp() : vigenteDesdeHistorial(fuente);
    }

    private TasaVigente vigenteBcrp() {
        Instant fallo = ultimoFalloBcrp.get();
        if (fallo != null && reloj.instant().getEpochSecond() - fallo.getEpochSecond() < ESPERA_TRAS_FALLO_SEGUNDOS) {
            return respaldo(FuenteTasa.BCRP);
        }
        try {
            TasaVigente vigente = construir(TasaOficial.deTipoCambio(tipoCambioProvider.obtenerTipoCambio()), Origen.PROVEEDOR, null);
            ultimoFalloBcrp.set(null);
            return vigente;
        } catch (ProveedorNoDisponibleException | NoProcessableExchangeRateException e) {
            log.warn("{} sin respuesta utilizable: {}", FuenteTasa.BCRP.codigo(), e.getMessage());
            ultimoFalloBcrp.set(reloj.instant());
            return respaldo(FuenteTasa.BCRP);
        }
    }

    private TasaVigente vigenteDesdeHistorial(FuenteTasa fuente) {
        boolean actualizado = sincronizacion.asegurarCobertura(fuente, sincronizacion.ventanaInicial(fuente));
        if (actualizado) {
            Optional<TasaOficial> ultima = historial.ultima(fuente);
            if (ultima.isPresent()) {
                return construir(ultima.get(), Origen.PROVEEDOR, null);
            }
        }
        return respaldo(fuente);
    }

    private TasaVigente respaldo(FuenteTasa fuente) {
        Optional<TasaOficial> ultima = historial.ultima(fuente);
        if (ultima.isPresent() && frescura.sirveComoRespaldo(fuente, ultima.get().fecha())) {
            return construir(ultima.get(), Origen.ALMACENADA, fuente.codigo()
                    + " no respondio; se muestra la ultima tasa almacenada, del " + ultima.get().fecha() + ".");
        }
        return new TasaVigente(fuente, null, Origen.NO_DISPONIBLE, 0, false,
                fuente.codigo() + " no responde y no hay una tasa almacenada reciente.");
    }

    private TasaVigente construir(TasaOficial tasa, Origen origen, String avisoOrigen) {
        long antiguedad = frescura.antiguedadDias(tasa.fecha());
        boolean desactualizada = frescura.desactualizada(tasa.fuente(), tasa.fecha());
        String aviso = avisoOrigen;
        if (desactualizada) {
            String detalle = "Dato desactualizado: tiene " + antiguedad + " dias de antiguedad (limite "
                    + frescura.umbralDias(tasa.fuente()) + ").";
            aviso = aviso == null ? detalle : aviso + " " + detalle;
        }
        return new TasaVigente(tasa.fuente(), tasa, origen, antiguedad, desactualizada, aviso);
    }
}
