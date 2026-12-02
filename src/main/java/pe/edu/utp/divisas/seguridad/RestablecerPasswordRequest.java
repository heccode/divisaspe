package pe.edu.utp.divisas.seguridad;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RestablecerPasswordRequest(
        @NotBlank(message = "token es obligatorio")
        @Size(max = 128, message = "token no es valido") String token,
        @NotBlank(message = "passwordNueva es obligatoria")
        @Size(min = 8, max = 72, message = "la contrasena nueva debe tener entre 8 y 72 caracteres")
        String passwordNueva) {
}
