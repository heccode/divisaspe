package pe.edu.utp.divisas.bancos;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Resources")
public class BancoController {

    private final BancoService service;

    public BancoController(BancoService service) {
        this.service = service;
    }

    @GetMapping("/api/v1/bancos")
    @Operation(summary = "Bancos autorizados para registrar cuentas")
    public List<BancoResponse> bancos() {
        return service.listarBancos();
    }
}
