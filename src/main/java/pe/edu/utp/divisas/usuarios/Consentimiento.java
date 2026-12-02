package pe.edu.utp.divisas.usuarios;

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
@Table(name = "consentimientos", indexes = @Index(columnList = "usuarioId, tipo"))
public class Consentimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long usuarioId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoConsentimiento tipo;

    @Column(nullable = false)
    private boolean otorgado;

    @Column(nullable = false, length = 20)
    private String versionTexto;

    @Column(nullable = false)
    private LocalDateTime fecha;

    protected Consentimiento() {
    }

    public Consentimiento(Long usuarioId, TipoConsentimiento tipo, boolean otorgado, String versionTexto) {
        this.usuarioId = usuarioId;
        this.tipo = tipo;
        this.otorgado = otorgado;
        this.versionTexto = versionTexto;
        this.fecha = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public TipoConsentimiento getTipo() { return tipo; }
    public boolean isOtorgado() { return otorgado; }
    public String getVersionTexto() { return versionTexto; }
    public LocalDateTime getFecha() { return fecha; }
}
