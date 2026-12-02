package pe.edu.utp.divisas.usuarios;

import jakarta.validation.constraints.NotNull;
import pe.edu.utp.divisas.divisas.Moneda;

public record PreferenciasRequest(
        @NotNull(message = "monedaOrigen es obligatoria") Moneda monedaOrigen,
        @NotNull(message = "monedaDestino es obligatoria") Moneda monedaDestino,
        @NotNull(message = "notificarOperaciones es obligatorio") Boolean notificarOperaciones,
        @NotNull(message = "notificarTipoCambio es obligatorio") Boolean notificarTipoCambio) {
}
