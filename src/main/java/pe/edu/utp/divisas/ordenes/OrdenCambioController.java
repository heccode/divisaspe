package pe.edu.utp.divisas.ordenes;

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

// Ordenes de cambio simuladas: requieren sesion y solo las ve su propietario.
@RestController
@Tag(name = "Resources")
@RequestMapping("/api/v1")
public class OrdenCambioController {

    private final CrearOrdenService crear;
    private final ConsultaOrdenesService consulta;
    private final CicloVidaOrdenService cicloVida;

    public OrdenCambioController(CrearOrdenService crear, ConsultaOrdenesService consulta,
                                 CicloVidaOrdenService cicloVida) {
        this.crear = crear;
        this.consulta = consulta;
        this.cicloVida = cicloVida;
    }

    @PostMapping("/ordenes")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crea una orden de cambio con una cotizacion aceptada y las cuentas de envio y recepcion")
    public OrdenResponse crear(@Valid @RequestBody CrearOrdenRequest request, @AuthenticationPrincipal Jwt jwt) {
        return crear.crear(SesionActual.usuarioId(jwt), request);
    }

    @GetMapping("/ordenes/{id}")
    @Operation(summary = "Detalle de una orden propia, con sus condiciones, cuentas y estado")
    public OrdenResponse obtener(@PathVariable String id, @AuthenticationPrincipal Jwt jwt) {
        return consulta.detalle(id, SesionActual.usuarioId(jwt));
    }

    @PostMapping("/ordenes/{id}/cancelar")
    @Operation(summary = "Cancela una orden que sigue pendiente de pago")
    public OrdenResponse cancelar(@PathVariable String id, @AuthenticationPrincipal Jwt jwt) {
        return cicloVida.cancelar(id, SesionActual.usuarioId(jwt));
    }

    @GetMapping("/usuarios/{usuarioId}/ordenes")
    @Operation(summary = "Ordenes de un usuario (las 50 mas recientes primero)")
    public List<OrdenResponse> listar(@PathVariable Long usuarioId, @AuthenticationPrincipal Jwt jwt) {
        SesionActual.exigirPropietario(jwt, usuarioId);
        return consulta.listar(usuarioId);
    }
}
