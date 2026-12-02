package pe.edu.utp.divisas.seguridad;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RecuperacionRequest(
        @NotBlank(message = "email es obligatorio")
        @Email(message = "email no es valido")
        @Size(max = 160, message = "email admite maximo 160 caracteres") String email) {
}
