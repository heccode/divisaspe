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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.utp.divisas.seguridad.EventoSeguridadResponse;
import pe.edu.utp.divisas.seguridad.EventoSeguridadService;
import pe.edu.utp.divisas.seguridad.SesionActual;

// Los permisos de cada ruta se exigen en SecurityConfig (/api/v1/admin/**).
@RestController
@Tag(name = "Resources")
@RequestMapping("/api/v1/admin/usuarios")
public class UsuarioAdminController {

    private final UsuarioAdminService service;
    private final EventoSeguridadService eventos;

    public UsuarioAdminController(UsuarioAdminService service, EventoSeguridadService eventos) {
        this.service = service;
        this.eventos = eventos;
    }

    @GetMapping
    @Operation(summary = "Lista usuarios (maximo 100, mas recientes primero) con filtro por estado o texto")
    public List<UsuarioResponse> listar(@RequestParam(required = false) EstadoCuenta estado,
                                        @RequestParam(required = false) String q) {
        return service.listar(estado, q);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene un usuario")
    public UsuarioResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PutMapping("/{id}/estado")
    @Operation(summary = "Activa, bloquea o inactiva una cuenta")
    public UsuarioResponse cambiarEstado(@PathVariable Long id, @Valid @RequestBody CambioEstadoRequest request,
                                         @AuthenticationPrincipal Jwt jwt) {
        return service.cambiarEstado(SesionActual.usuarioId(jwt), id, request);
    }

    @PutMapping("/{id}/rol")
    @Operation(summary = "Asigna el rol CLIENTE o ADMINISTRADOR")
    public UsuarioResponse cambiarRol(@PathVariable Long id, @Valid @RequestBody CambioRolRequest request,
                                      @AuthenticationPrincipal Jwt jwt) {
        return service.cambiarRol(SesionActual.usuarioId(jwt), id, request);
    }

    @GetMapping("/{id}/eventos-seguridad")
    @Operation(summary = "Eventos de seguridad recientes de un usuario")
    public List<EventoSeguridadResponse> eventosSeguridad(@PathVariable Long id) {
        service.obtener(id);
        return eventos.recientes(id);
    }
}
