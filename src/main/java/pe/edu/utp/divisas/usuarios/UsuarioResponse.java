package pe.edu.utp.divisas.usuarios;

import java.time.LocalDateTime;

public record UsuarioResponse(
        Long id,
        String nombre,
        String apellidos,
        TipoDocumento tipoDocumento,
        String numeroDocumento,
        String email,
        String ruc,
        EstadoCuenta estado,
        Rol rol,
        boolean correoVerificado,
        LocalDateTime fechaRegistro,
        LocalDateTime fechaActualizacion) {
}
