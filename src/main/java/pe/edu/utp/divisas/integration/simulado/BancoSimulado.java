package pe.edu.utp.divisas.integration.simulado;

import java.util.Locale;
import java.util.UUID;
import org.springframework.stereotype.Component;
import pe.edu.utp.divisas.liquidacion.ResultadoDesembolso;
import pe.edu.utp.divisas.liquidacion.ServicioDesembolsos;
import pe.edu.utp.divisas.liquidacion.SolicitudDesembolso;
import pe.edu.utp.divisas.pagos.PasarelaTransferencias;
import pe.edu.utp.divisas.pagos.ResultadoSimulado;
import pe.edu.utp.divisas.pagos.ResultadoTransferencia;
import pe.edu.utp.divisas.pagos.SolicitudTransferencia;

// Entidad financiera simulada: confirma transferencias y desembolsa sin mover dinero. El resultado lo decide el
// cliente de la simulacion (aprobar o rechazar) para poder mostrar ambos caminos.
@Component
public class BancoSimulado implements PasarelaTransferencias, ServicioDesembolsos {

    @Override
    public ResultadoTransferencia confirmar(SolicitudTransferencia s) {
        String referencia = referencia("TRF-SIM-");
        if (s.resultadoSimulado() == ResultadoSimulado.RECHAZAR) {
            return new ResultadoTransferencia(false, referencia,
                    "El banco simulado no encontró la transferencia indicada (rechazo simulado).");
        }
        return new ResultadoTransferencia(true, referencia, null);
    }

    @Override
    public ResultadoDesembolso desembolsar(SolicitudDesembolso s) {
        String referencia = referencia("DSB-SIM-");
        if (s.resultadoSimulado() == ResultadoSimulado.RECHAZAR) {
            return new ResultadoDesembolso(false, referencia,
                    "El banco simulado rechazó el abono en la cuenta de destino (rechazo simulado).");
        }
        return new ResultadoDesembolso(true, referencia, null);
    }

    private static String referencia(String prefijo) {
        return prefijo + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase(Locale.ROOT);
    }
}
