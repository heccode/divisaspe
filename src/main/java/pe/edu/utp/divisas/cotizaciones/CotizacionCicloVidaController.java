package pe.edu.utp.divisas.cotizaciones;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.utp.divisas.seguridad.SesionActual;

// Cotizaciones identificables con vigencia: requieren sesion y solo las ve su propietario.
@RestController
@Tag(name = "Resources")
@RequestMapping("/api/v1")
public class CotizacionCicloVidaController {

    private final GeneradorCotizacionService generador;
    private final ConsultaCotizacionesService consulta;
    private final CicloVidaCotizacionService cicloVida;

    public CotizacionCicloVidaController(GeneradorCotizacionService generador, ConsultaCotizacionesService consulta,
                                         CicloVidaCotizacionService cicloVida) {
        this.generador = generador;
        this.consulta = consulta;
        this.cicloVida = cicloVida;
    }

    @PostMapping("/cotizaciones")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Emite una cotizacion con identificador, condiciones fijas y fecha de vencimiento")
    public CotizacionDetalleResponse emitir(@Valid @RequestBody CotizacionRequest request,
                                            @AuthenticationPrincipal Jwt jwt) {
        return generador.generar(SesionActual.usuarioId(jwt), request);
    }

    @GetMapping("/cotizaciones/{id}")
    @Operation(summary = "Consulta una cotizacion propia con su estado y vigencia restante")
    public CotizacionDetalleResponse obtener(@PathVariable String id, @AuthenticationPrincipal Jwt jwt) {
        return consulta.detalle(id, SesionActual.usuarioId(jwt));
    }

    @PostMapping("/cotizaciones/{id}/aceptar")
    @Operation(summary = "Acepta una cotizacion vigente; conserva sus condiciones hasta el vencimiento")
    public CotizacionDetalleResponse aceptar(@PathVariable String id, @AuthenticationPrincipal Jwt jwt) {
        return cicloVida.aceptar(id, SesionActual.usuarioId(jwt));
    }

    @PostMapping("/cotizaciones/{id}/cancelar")
    @Operation(summary = "Cancela una cotizacion vigente o aceptada que aun no se haya usado")
    public CotizacionDetalleResponse cancelar(@PathVariable String id, @AuthenticationPrincipal Jwt jwt) {
        return cicloVida.cancelar(id, SesionActual.usuarioId(jwt));
    }

    @GetMapping("/usuarios/{usuarioId}/cotizaciones")
    @Operation(summary = "Cotizaciones de un usuario (las 50 mas recientes primero)")
    public List<CotizacionDetalleResponse> listar(@PathVariable Long usuarioId, @AuthenticationPrincipal Jwt jwt) {
        SesionActual.exigirPropietario(jwt, usuarioId);
        return consulta.listar(usuarioId);
    }
}
