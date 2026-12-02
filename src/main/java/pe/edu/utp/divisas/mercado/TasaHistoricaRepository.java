package pe.edu.utp.divisas.mercado;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TasaHistoricaRepository extends JpaRepository<TasaHistorica, Long> {

    List<TasaHistorica> findByFuenteAndFechaBetweenOrderByFechaAsc(FuenteTasa fuente, LocalDate desde, LocalDate hasta);

    Optional<TasaHistorica> findFirstByFuenteOrderByFechaDesc(FuenteTasa fuente);

    Optional<TasaHistorica> findFirstByFuenteAndFechaLessThanEqualOrderByFechaDesc(FuenteTasa fuente, LocalDate fecha);
}
