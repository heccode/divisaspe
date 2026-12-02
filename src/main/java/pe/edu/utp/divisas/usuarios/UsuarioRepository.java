package pe.edu.utp.divisas.usuarios;

import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from Usuario u where u.id = :id")
    Optional<Usuario> bloquearPorId(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from Usuario u where u.email = :email")
    Optional<Usuario> bloquearPorEmail(@Param("email") String email);

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);

    @Modifying
    @Query("update Usuario u set u.intentosFallidos = u.intentosFallidos + 1 where u.id = :id")
    int incrementarIntentos(@Param("id") Long id);

    @Query("select u.intentosFallidos from Usuario u where u.id = :id")
    int intentosFallidos(@Param("id") Long id);

    @Modifying
    @Query("update Usuario u set u.bloqueadoHasta = :hasta where u.id = :id")
    int bloquearHasta(@Param("id") Long id, @Param("hasta") LocalDateTime hasta);

    @Modifying
    @Query("update Usuario u set u.intentosFallidos = 0, u.bloqueadoHasta = null where u.id = :id")
    int reiniciarIntentos(@Param("id") Long id);

    @Query("select u from Usuario u where (:estado is null or u.estado = :estado) and (:texto is null "
            + "or lower(u.email) like lower(concat('%', :texto, '%')) or lower(u.nombre) like lower(concat('%', :texto, '%'))) "
            + "order by u.id desc")
    List<Usuario> buscar(@Param("estado") EstadoCuenta estado, @Param("texto") String texto, Pageable pagina);
}
