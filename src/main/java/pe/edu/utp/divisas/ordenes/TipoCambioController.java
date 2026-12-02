package pe.edu.utp.divisas.ordenes;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.utp.divisas.mercado.TipoCambio;

@RestController
@Tag(name = "Resources")
@RequestMapping("/api/v1/tipo-cambio")
public class TipoCambioController {

    private final OperacionOrchestrator orchestrator;

    public TipoCambioController(OperacionOrchestrator orchestrator) {
        this.orchestrator = orchestrator;
    }

    @GetMapping
    @Operation(summary = "Obtiene el tipo de cambio compra/venta normalizado desde BCRPData")
    public TipoCambio obtener() {
        return orchestrator.consultarTipoCambio();
    }
}
