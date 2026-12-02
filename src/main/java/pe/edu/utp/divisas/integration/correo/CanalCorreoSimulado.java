package pe.edu.utp.divisas.integration.correo;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import pe.edu.utp.divisas.transversales.CanalCorreo;
import pe.edu.utp.divisas.transversales.MensajeCorreo;

@Component
public class CanalCorreoSimulado implements CanalCorreo {

    private static final Logger CORREO = LoggerFactory.getLogger("correo.simulado");
    private static final int MAXIMO_MENSAJES = 1000;

    private final boolean desarrollo;
    private final boolean bandejaHabilitada;
    private final Clock reloj;
    private final Map<Long, MensajeCorreo> verificaciones = new LinkedHashMap<>();

    public CanalCorreoSimulado(@Value("${seguridad.correo.modo}") String modo, Clock reloj) {
        this.desarrollo = "desarrollo".equalsIgnoreCase(modo);
        this.bandejaHabilitada = desarrollo || "simulado".equalsIgnoreCase(modo);
        this.reloj = reloj;
    }

    @Override
    public void enviar(String destinatario, String asunto, String cuerpo) {
        if (desarrollo) {
            CORREO.info("Correo simulado para={} asunto=\"{}\"\n{}", destinatario, asunto, cuerpo);
        } else {
            CORREO.info("Correo no enviado (sin proveedor) asunto=\"{}\"", asunto);
        }
    }

    @Override
    public void enviarVerificacion(Long usuarioId, String destinatario, String asunto, String cuerpo,
                                   String token, String enlace) {
        enviar(destinatario, asunto, cuerpo);
        if (!bandejaHabilitada) {
            return;
        }
        synchronized (verificaciones) {
            verificaciones.remove(usuarioId);
            verificaciones.put(usuarioId, new MensajeCorreo(asunto, token, enlace, LocalDateTime.now(reloj)));
            if (verificaciones.size() > MAXIMO_MENSAJES) {
                verificaciones.remove(verificaciones.keySet().iterator().next());
            }
        }
    }

    @Override
    public Optional<MensajeCorreo> verificacionSimulada(Long usuarioId) {
        synchronized (verificaciones) {
            return Optional.ofNullable(verificaciones.get(usuarioId));
        }
    }
}
