package pe.edu.utp.divisas.transversales;

import java.util.Optional;

public interface CanalCorreo {

    void enviar(String destinatario, String asunto, String cuerpo);

    default void enviarVerificacion(Long usuarioId, String destinatario, String asunto, String cuerpo,
                                    String token, String enlace) {
        enviar(destinatario, asunto, cuerpo);
    }

    default Optional<MensajeCorreo> verificacionSimulada(Long usuarioId) {
        return Optional.empty();
    }
}
