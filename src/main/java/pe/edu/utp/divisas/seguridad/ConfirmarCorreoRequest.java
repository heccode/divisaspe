package pe.edu.utp.divisas.seguridad;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ConfirmarCorreoRequest(
        @NotBlank(message = "token es obligatorio")
        @Size(max = 128, message = "token no es valido") String token) {
}
