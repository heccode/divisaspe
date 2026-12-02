package pe.edu.utp.divisas.divisas;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Resources")
@RequestMapping("/api/v1/divisas")
public class DivisaController {

    private final DivisaService divisas;

    public DivisaController(DivisaService divisas) {
        this.divisas = divisas;
    }

    @GetMapping
    @Operation(summary = "Lista las divisas admitidas (USD y PEN)")
    public List<Divisa> listar() {
        return divisas.listarDivisas();
    }
}
