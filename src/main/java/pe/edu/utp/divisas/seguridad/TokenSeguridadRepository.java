package pe.edu.utp.divisas.seguridad;

import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TokenSeguridadRepository extends JpaRepository<TokenSeguridad, Long> {

    Optional<TokenSeguridad> findByHashToken(String hashToken);

    boolean existsByHashTokenAndUsuarioIdAndTipoAndUsadoEnIsNullAndExpiraEnAfter(
            String hashToken, Long usuarioId, TipoToken tipo, LocalDateTime ahora);

    Optional<TokenSeguridad> findFirstByUsuarioIdAndTipoOrderByCreadoEnDesc(Long usuarioId, TipoToken tipo);

    @Modifying
    @Query("update TokenSeguridad t set t.usadoEn = :ahora "
            + "where t.hashToken = :hash and t.tipo = :tipo and t.usadoEn is null and t.expiraEn > :ahora")
    int consumir(@Param("hash") String hash, @Param("tipo") TipoToken tipo, @Param("ahora") LocalDateTime ahora);

    @Modifying
    @Query("update TokenSeguridad t set t.usadoEn = :ahora "
            + "where t.usuarioId = :usuarioId and t.tipo = :tipo and t.usadoEn is null")
    int invalidarPendientes(@Param("usuarioId") Long usuarioId, @Param("tipo") TipoToken tipo,
                            @Param("ahora") LocalDateTime ahora);
}
