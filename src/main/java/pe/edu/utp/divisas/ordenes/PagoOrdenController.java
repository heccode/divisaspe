package pe.edu.utp.divisas.ordenes;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.utp.divisas.comprobantes.ComprobanteResponse;
import pe.edu.utp.divisas.comprobantes.ComprobanteService;
import pe.edu.utp.divisas.seguridad.SesionActual;

// Pago, liquidacion y comprobante simulados de una orden propia. No mueven dinero real.
@RestController
@Tag(name = "Resources")
@RequestMapping("/api/v1/ordenes/{id}")
public class PagoOrdenController {

    private final PagoOrdenService pagoOrden;
    private final ComprobanteService comprobantes;

    public PagoOrdenController(PagoOrdenService pagoOrden, ComprobanteService comprobantes) {
        this.pagoOrden = pagoOrden;
        this.comprobantes = comprobantes;
    }

    @GetMapping("/liquidacion")
    @Operation(summary = "Instrucciones, pagos, desembolso y comprobante simulados de una orden")
    public LiquidacionOrdenResponse estado(@PathVariable String id, @AuthenticationPrincipal Jwt jwt) {
        return pagoOrden.estado(id, SesionActual.usuarioId(jwt));
    }

    @PostMapping("/instrucciones-pago")
    @Operation(summary = "Genera (o devuelve) las instrucciones de pago ficticias de una orden pendiente")
    public LiquidacionOrdenResponse instrucciones(@PathVariable String id, @AuthenticationPrincipal Jwt jwt) {
        return pagoOrden.generarInstrucciones(id, SesionActual.usuarioId(jwt));
    }

    @PostMapping("/pagos")
    @Operation(summary = "Simula la confirmacion de la transferencia: valida importe y moneda y consulta al banco simulado")
    public LiquidacionOrdenResponse pagar(@PathVariable String id, @Valid @RequestBody PagoSimuladoRequest request,
                                          @AuthenticationPrincipal Jwt jwt) {
        return pagoOrden.pagar(id, SesionActual.usuarioId(jwt), request);
    }

    @PostMapping("/liquidacion")
    @Operation(summary = "Simula el desembolso de una orden con el pago confirmado y la completa")
    public LiquidacionOrdenResponse liquidar(@PathVariable String id,
                                             @RequestBody(required = false) DesembolsoSimuladoRequest request,
                                             @AuthenticationPrincipal Jwt jwt) {
        return pagoOrden.liquidar(id, SesionActual.usuarioId(jwt), request);
    }

    @GetMapping("/comprobante")
    @Operation(summary = "Comprobante simulado de una orden completada")
    public ComprobanteResponse comprobante(@PathVariable String id, @AuthenticationPrincipal Jwt jwt) {
        return comprobantes.deLaOrden(id, SesionActual.usuarioId(jwt));
    }
}
