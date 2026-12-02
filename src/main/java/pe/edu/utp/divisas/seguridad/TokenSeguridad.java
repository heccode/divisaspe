package pe.edu.utp.divisas.seguridad;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "tokens_seguridad", indexes = @Index(columnList = "usuarioId, tipo"))
public class TokenSeguridad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long usuarioId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private TipoToken tipo;

    @Column(nullable = false, unique = true, length = 64)
    private String hashToken;

    @Column(nullable = false)
    private LocalDateTime creadoEn;

    @Column(nullable = false)
    private LocalDateTime expiraEn;

    private LocalDateTime usadoEn;

    protected TokenSeguridad() {
    }

    public TokenSeguridad(Long usuarioId, TipoToken tipo, String hashToken, LocalDateTime creadoEn, LocalDateTime expiraEn) {
        this.usuarioId = usuarioId;
        this.tipo = tipo;
        this.hashToken = hashToken;
        this.creadoEn = creadoEn;
        this.expiraEn = expiraEn;
    }

    public Long getUsuarioId() { return usuarioId; }
    public LocalDateTime getCreadoEn() { return creadoEn; }
}
