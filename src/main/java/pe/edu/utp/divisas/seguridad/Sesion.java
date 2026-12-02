package pe.edu.utp.divisas.seguridad;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "sesiones", indexes = @Index(columnList = "usuarioId"))
public class Sesion {

    @Id
    @Column(length = 36)
    private String id;

    @Column(nullable = false)
    private Long usuarioId;

    @Column(nullable = false)
    private LocalDateTime creadaEn;

    @Column(nullable = false)
    private LocalDateTime expiraEn;

    private LocalDateTime revocadaEn;

    protected Sesion() {
    }

    public Sesion(String id, Long usuarioId, LocalDateTime creadaEn, LocalDateTime expiraEn) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.creadaEn = creadaEn;
        this.expiraEn = expiraEn;
    }
}
