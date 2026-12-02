package pe.edu.utp.divisas.transversales;

import java.time.LocalDateTime;

public record MensajeCorreo(String asunto, String token, String enlace, LocalDateTime fecha) {
}
