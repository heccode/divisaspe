package pe.edu.utp.divisas.bancos;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CuentaBancariaRepository extends JpaRepository<CuentaBancaria, Long> {

    List<CuentaBancaria> findByUsuarioIdOrderByFechaRegistroDescIdDesc(Long usuarioId);

    boolean existsByUsuarioIdAndFlujoAndCci(Long usuarioId, FlujoCuenta flujo, String cci);
}
