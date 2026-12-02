package pe.edu.utp.divisas.ordenes;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CrearOrdenRequest(
        @NotBlank(message = "cotizacionId es obligatorio") String cotizacionId,
        @NotNull(message = "cuentaOrigenId es obligatoria") Long cuentaOrigenId,
        @NotNull(message = "cuentaDestinoId es obligatoria") Long cuentaDestinoId,
        @AssertTrue(message = "Debes confirmar las condiciones de la operación") boolean aceptaCondiciones) {
}
