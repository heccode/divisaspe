package pe.edu.utp.divisas.mercado;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Resources")
@RequestMapping("/api/v1/mercado")
public class MercadoController {

    private final TasaOficialService tasaOficialService;
    private final ConsultaTasasService consultaService;
    private final ComparadorFuentesService comparador;
    private final FrescuraTasasService frescura;

    public MercadoController(TasaOficialService tasaOficialService, ConsultaTasasService consultaService,
                             ComparadorFuentesService comparador, FrescuraTasasService frescura) {
        this.tasaOficialService = tasaOficialService;
        this.consultaService = consultaService;
        this.comparador = comparador;
        this.frescura = frescura;
    }

    @GetMapping("/tasas/actual")
    @Operation(summary = "Tasa oficial mas reciente de cada fuente, con fecha, antiguedad, origen del dato y aviso de desactualizacion")
    public List<TasaVigenteResponse> actual() {
        return Arrays.stream(FuenteTasa.values())
                .map(f -> TasaVigenteResponse.de(tasaOficialService.vigente(f), frescura.umbralDias(f)))
                .toList();
    }

    @GetMapping("/tasas/historial")
    @Operation(summary = "Historial de tasas de una fuente en un rango de fechas (por defecto, los ultimos 30 dias de BCRPData)")
    public HistorialTasasResponse historial(
            @RequestParam(required = false) String fuente,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return consultaService.historial(fuente, desde, hasta);
    }

    @GetMapping("/tasas/fecha/{fecha}")
    @Operation(summary = "Tasa de una fecha; si ese dia no hay publicacion, la ultima publicada antes")
    public TasaPorFechaResponse porFecha(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam(required = false) String fuente) {
        return consultaService.porFecha(fuente, fecha);
    }

    @GetMapping("/comparacion")
    @Operation(summary = "Compara el Tesoro de EE. UU. con BCRPData en las fechas en que ambas fuentes son comparables")
    public ComparacionResponse comparacion(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return comparador.comparar(desde, hasta);
    }
}
