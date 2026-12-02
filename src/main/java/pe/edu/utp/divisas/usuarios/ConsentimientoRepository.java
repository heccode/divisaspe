package pe.edu.utp.divisas.usuarios;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConsentimientoRepository extends JpaRepository<Consentimiento, Long> {

    List<Consentimiento> findByUsuarioIdOrderByIdAsc(Long usuarioId);
}
