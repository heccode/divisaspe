package pe.edu.utp.divisas.cotizaciones;

import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

// Marca como expiradas las cotizaciones abiertas cuyo plazo ya paso, aunque nadie las consulte.
@Component
@EnableScheduling
public class ExpiracionCotizacionesJob {

    private static final Logger log = LoggerFactory.getLogger(ExpiracionCotizacionesJob.class);

    private final CicloVidaCotizacionService cicloVida;

    public ExpiracionCotizacionesJob(CicloVidaCotizacionService cicloVida) {
        this.cicloVida = cicloVida;
    }

    @Scheduled(fixedDelayString = "${cotizaciones.barrido-segundos:60}", initialDelayString = "${cotizaciones.barrido-segundos:60}",
            timeUnit = TimeUnit.SECONDS)
    void expirar() {
        try {
            cicloVida.expirarVencidas();
        } catch (RuntimeException e) {
            log.warn("No se pudieron expirar las cotizaciones vencidas: {}", e.getMessage());
        }
    }
}
