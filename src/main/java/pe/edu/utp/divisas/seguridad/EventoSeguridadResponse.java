package pe.edu.utp.divisas.seguridad;

import java.time.LocalDateTime;

public record EventoSeguridadResponse(Long id, String tipo, String detalle, LocalDateTime fecha) {
}
