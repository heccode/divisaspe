package pe.edu.utp.divisas.usuarios;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.utp.divisas.seguridad.EventoSeguridadResponse;
import pe.edu.utp.divisas.seguridad.EventoSeguridadService;
import pe.edu.utp.divisas.seguridad.SesionActual;

@RestController
@Tag(name = "Resources")
@RequestMapping("/api/v1/usuarios/{id}")
public class PerfilController {

    private final PreferenciaService preferencias;
    private final ConsentimientoService consentimientos;
    private final EventoSeguridadService eventos;
    private final UsuarioService usuarios;

    public PerfilController(PreferenciaService preferencias, ConsentimientoService consentimientos,
                            EventoSeguridadService eventos, UsuarioService usuarios) {
        this.preferencias = preferencias;
        this.consentimientos = consentimientos;
        this.eventos = eventos;
        this.usuarios = usuarios;
    }

    @GetMapping("/preferencias")
    @Operation(summary = "Preferencias del usuario de la sesion (solo el propio)")
    public PreferenciasResponse preferencias(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        SesionActual.exigirPropietario(jwt, id);
        return preferencias.obtener(id);
    }

    @PutMapping("/preferencias")
    @Operation(summary = "Actualiza las preferencias del usuario de la sesion")
    public PreferenciasResponse actualizarPreferencias(@PathVariable Long id, @Valid @RequestBody PreferenciasRequest request,
                                                       @AuthenticationPrincipal Jwt jwt) {
        SesionActual.exigirPropietario(jwt, id);
        return preferencias.actualizar(id, request);
    }

    @GetMapping("/consentimientos")
    @Operation(summary = "Consentimientos vigentes del usuario de la sesion")
    public List<ConsentimientoResponse> consentimientos(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        SesionActual.exigirPropietario(jwt, id);
        return consentimientos.listar(id);
    }

    @PutMapping("/consentimientos")
    @Operation(summary = "Otorga o revoca un consentimiento opcional del usuario de la sesion")
    public List<ConsentimientoResponse> actualizarConsentimiento(@PathVariable Long id,
                                                                 @Valid @RequestBody ConsentimientoRequest request,
                                                                 @AuthenticationPrincipal Jwt jwt) {
        SesionActual.exigirPropietario(jwt, id);
        return consentimientos.actualizar(id, request);
    }

    @GetMapping("/eventos-seguridad")
    @Operation(summary = "Actividad de seguridad reciente del usuario de la sesion")
    public List<EventoSeguridadResponse> eventosSeguridad(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        SesionActual.exigirPropietario(jwt, id);
        usuarios.verificarExiste(id);
        return eventos.recientes(id);
    }
}
