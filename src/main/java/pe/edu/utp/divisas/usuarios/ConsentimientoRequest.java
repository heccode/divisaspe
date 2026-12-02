package pe.edu.utp.divisas.usuarios;

import jakarta.validation.constraints.NotNull;

public record ConsentimientoRequest(
        @NotNull(message = "tipo es obligatorio") TipoConsentimiento tipo,
        @NotNull(message = "otorgado es obligatorio") Boolean otorgado) {
}
