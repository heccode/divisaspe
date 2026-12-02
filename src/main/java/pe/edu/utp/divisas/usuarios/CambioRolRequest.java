package pe.edu.utp.divisas.usuarios;

import jakarta.validation.constraints.NotNull;

public record CambioRolRequest(@NotNull(message = "rol es obligatorio") Rol rol) {
}
