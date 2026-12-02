package pe.edu.utp.divisas.mercado;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Arrays;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.utp.divisas.seguridad.SesionActual;
import pe.edu.utp.divisas.transversales.AuditoriaService;

// El permiso MERCADO_GESTIONAR se exige en SecurityConfig (/api/v1/admin/mercado/**).
@RestController
@Tag(name = "Resources")
@RequestMapping("/api/v1/admin/mercado")
public class MercadoAdminController {

    public record ResultadoResponse(String fuente, java.time.LocalDate desde, java.time.LocalDate hasta,
                                    int obtenidas, int nuevasOCorregidas) {
    }

    private final SincronizacionTasasService sincronizacion;
    private final AuditoriaService auditoria;

    public MercadoAdminController(SincronizacionTasasService sincronizacion, AuditoriaService auditoria) {
        this.sincronizacion = sincronizacion;
        this.auditoria = auditoria;
    }

    @PostMapping("/sincronizar")
    @Operation(summary = "Fuerza la sincronizacion del historial de tasas (todas las fuentes o la indicada)")
    public List<ResultadoResponse> sincronizar(@RequestParam(required = false) String fuente,
                                               @AuthenticationPrincipal Jwt jwt) {
        List<FuenteTasa> fuentes = fuente == null ? Arrays.asList(FuenteTasa.values())
                : List.of(FuenteTasa.desdeTexto(fuente));
        List<ResultadoResponse> resultados = fuentes.stream()
                .map(f -> sincronizacion.sincronizar(f, sincronizacion.ventanaInicial(f)))
                .map(r -> new ResultadoResponse(r.fuente().codigo(), r.rango().desde(), r.rango().hasta(),
                        r.obtenidas(), r.cambios()))
                .toList();
        auditoria.registrarEvento("TASAS_SINCRONIZADAS", SesionActual.usuarioId(jwt), "fuentes=" + fuentes);
        return resultados;
    }
}
