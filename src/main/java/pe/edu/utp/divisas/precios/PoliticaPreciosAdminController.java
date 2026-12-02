package pe.edu.utp.divisas.precios;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.utp.divisas.seguridad.SesionActual;

// El permiso MERCADO_GESTIONAR se exige en SecurityConfig (/api/v1/admin/politica-precios).
@RestController
@Tag(name = "Resources")
@RequestMapping("/api/v1/admin/politica-precios")
public class PoliticaPreciosAdminController {

    private final PoliticaPreciosService service;

    public PoliticaPreciosAdminController(PoliticaPreciosService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Consulta la politica de precios vigente (margenes, comisiones y limites simulados)")
    public PoliticaPreciosResponse consultar() {
        return PoliticaPreciosResponse.de(service.vigente());
    }

    @PutMapping
    @Operation(summary = "Actualiza la politica de precios vigente")
    public PoliticaPreciosResponse actualizar(@Valid @RequestBody PoliticaPreciosRequest request,
                                              @AuthenticationPrincipal Jwt jwt) {
        return PoliticaPreciosResponse.de(service.actualizar(request.valores(), SesionActual.usuarioId(jwt)));
    }
}
