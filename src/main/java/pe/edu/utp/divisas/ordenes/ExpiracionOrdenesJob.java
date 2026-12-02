package pe.edu.utp.divisas.ordenes;

import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

// Vence las ordenes que siguen esperando el pago pasado su plazo, aunque nadie las consulte.
@Component
public class ExpiracionOrdenesJob {

    private static final Logger log = LoggerFactory.getLogger(ExpiracionOrdenesJob.class);

    private final CicloVidaOrdenService cicloVida;

    public ExpiracionOrdenesJob(CicloVidaOrdenService cicloVida) {
        this.cicloVida = cicloVida;
    }

    @Scheduled(fixedDelayString = "${ordenes.barrido-segundos:60}", initialDelayString = "${ordenes.barrido-segundos:60}",
            timeUnit = TimeUnit.SECONDS)
    void vencer() {
        try {
            cicloVida.vencerPendientes();
        } catch (RuntimeException e) {
            log.warn("No se pudieron vencer las ordenes pendientes: {}", e.getMessage());
        }
    }
}
