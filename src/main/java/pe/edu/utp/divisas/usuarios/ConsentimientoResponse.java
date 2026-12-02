package pe.edu.utp.divisas.usuarios;

import java.time.LocalDateTime;

public record ConsentimientoResponse(
        TipoConsentimiento tipo,
        String titulo,
        boolean obligatorio,
        boolean otorgado,
        String versionTexto,
        LocalDateTime fecha) {
}
