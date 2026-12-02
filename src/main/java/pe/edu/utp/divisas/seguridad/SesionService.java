package pe.edu.utp.divisas.seguridad;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SesionService {

    private final SesionRepository sesiones;

    public SesionService(SesionRepository sesiones) {
        this.sesiones = sesiones;
    }

    @Transactional
    public void registrar(String id, Long usuarioId, Instant expira) {
        sesiones.depurarVencidas(LocalDateTime.now().minusDays(1));
        sesiones.save(new Sesion(id, usuarioId, LocalDateTime.now(), LocalDateTime.ofInstant(expira, ZoneId.systemDefault())));
    }

    @Transactional(readOnly = true)
    public boolean esVigente(String id) {
        return id != null && sesiones.existsByIdAndRevocadaEnIsNullAndExpiraEnAfter(id, LocalDateTime.now());
    }

    @Transactional
    public void revocar(String id) {
        sesiones.revocar(id, LocalDateTime.now());
    }

    @Transactional
    public void revocarDelUsuario(Long usuarioId, String excepto) {
        sesiones.revocarDelUsuario(usuarioId, excepto, LocalDateTime.now());
    }
}
