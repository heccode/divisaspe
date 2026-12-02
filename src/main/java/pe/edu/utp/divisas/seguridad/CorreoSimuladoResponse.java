package pe.edu.utp.divisas.seguridad;

import java.time.LocalDateTime;

// Mensaje de verificacion retenido por el correo simulado. Solo existe mientras no haya un proveedor real de correo.
public record CorreoSimuladoResponse(String asunto, String enlace, LocalDateTime fecha, String aviso) {

    public static final String AVISO =
            "SIMULACIÓN: DivisaPE no envía correos reales. Este es el mensaje que llegaría a tu bandeja.";
}
