package pe.edu.utp.divisas.seguridad;

import java.time.Instant;
import pe.edu.utp.divisas.usuarios.UsuarioResponse;

public record AuthResponse(String token, String tipo, Instant expiraEn, UsuarioResponse usuario) {
}
