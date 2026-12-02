package pe.edu.utp.divisas.mercado;

import java.util.concurrent.atomic.AtomicReference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

// Cada tipo de cambio obtenido del proveedor se guarda en el historial; un fallo al guardar no afecta la consulta.
@Component
@Primary
public class TipoCambioConHistorial implements TipoCambioProvider {

    private static final Logger log = LoggerFactory.getLogger(TipoCambioConHistorial.class);

    private final TipoCambioProvider origen;
    private final HistorialTasasService historial;
    private final AtomicReference<TasaOficial> ultimaGuardada = new AtomicReference<>();

    public TipoCambioConHistorial(@Qualifier("camelTipoCambioProvider") TipoCambioProvider origen,
                                  HistorialTasasService historial) {
        this.origen = origen;
        this.historial = historial;
    }

    @Override
    public TipoCambio obtenerTipoCambio() {
        TipoCambio tipoCambio = origen.obtenerTipoCambio();
        TasaOficial tasa = TasaOficial.deTipoCambio(tipoCambio);
        if (!tasa.equals(ultimaGuardada.get())) {
            try {
                historial.guardar(java.util.List.of(tasa));
                ultimaGuardada.set(tasa);
            } catch (RuntimeException e) {
                log.warn("No se pudo guardar la tasa en el historial: {}", e.getMessage());
            }
        }
        return tipoCambio;
    }
}
