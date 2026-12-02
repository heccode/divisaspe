package pe.edu.utp.divisas.cotizaciones;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Resources")
@RequestMapping("/api/v1/cotizaciones")
public class CotizacionController {

    private final CotizacionService cotizacionService;
    private final OfertaService ofertaService;

    public CotizacionController(CotizacionService cotizacionService, OfertaService ofertaService) {
        this.cotizacionService = cotizacionService;
        this.ofertaService = ofertaService;
    }

    @PostMapping("/referencial")
    @Operation(summary = "Cotiza un monto entre USD y PEN sin guardarlo en el historial")
    public CotizacionResponse cotizar(@Valid @RequestBody CotizacionRequest request) {
        return cotizacionService.generarCotizacion(request);
    }

    @PostMapping("/oferta")
    @Operation(summary = "Oferta de DivisaPE: tasa oficial, margen, comision y monto estimado (simulada, no se guarda)")
    public OfertaResponse ofertar(@Valid @RequestBody CotizacionRequest request) {
        return ofertaService.cotizar(request);
    }

    @GetMapping("/tasas-ofrecidas")
    @Operation(summary = "Tasas oficiales y tasas ofrecidas por DivisaPE, con comision y limites por operacion")
    public TasasOfrecidasResponse tasasOfrecidas() {
        return ofertaService.tasasOfrecidas();
    }
}
