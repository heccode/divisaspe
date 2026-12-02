package pe.edu.utp.divisas.ordenes;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OperacionRepository extends JpaRepository<Operacion, Long> {

    boolean existsByOrdenId(String ordenId);

    List<Operacion> findByUsuarioIdOrderByFechaOperacionDescIdDesc(Long usuarioId);
}
