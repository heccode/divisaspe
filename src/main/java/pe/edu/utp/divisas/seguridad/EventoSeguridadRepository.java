package pe.edu.utp.divisas.seguridad;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventoSeguridadRepository extends JpaRepository<EventoSeguridad, Long> {

    List<EventoSeguridad> findTop50ByUsuarioIdOrderByFechaDescIdDesc(Long usuarioId);
}
