package pe.edu.utp.divisas.seguridad;

import java.time.LocalDateTime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SesionRepository extends JpaRepository<Sesion, String> {

    boolean existsByIdAndRevocadaEnIsNullAndExpiraEnAfter(String id, LocalDateTime ahora);

    @Modifying
    @Query("update Sesion s set s.revocadaEn = :ahora where s.id = :id and s.revocadaEn is null")
    int revocar(@Param("id") String id, @Param("ahora") LocalDateTime ahora);

    @Modifying
    @Query("update Sesion s set s.revocadaEn = :ahora "
            + "where s.usuarioId = :usuarioId and s.revocadaEn is null and (:excepto is null or s.id <> :excepto)")
    int revocarDelUsuario(@Param("usuarioId") Long usuarioId, @Param("excepto") String excepto,
                          @Param("ahora") LocalDateTime ahora);

    @Modifying
    @Query("delete from Sesion s where s.expiraEn < :limite")
    int depurarVencidas(@Param("limite") LocalDateTime limite);
}
