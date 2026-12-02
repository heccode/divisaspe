package pe.edu.utp.divisas.usuarios;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CambioEstadoRequest(
        @NotNull(message = "estado es obligatorio") EstadoCuenta estado,
        @Size(max = 150, message = "motivo admite maximo 150 caracteres") String motivo) {
}
