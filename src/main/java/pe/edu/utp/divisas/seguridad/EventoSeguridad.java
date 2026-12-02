package pe.edu.utp.divisas.seguridad;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "eventos_seguridad", indexes = @Index(columnList = "usuarioId, fecha"))
public class EventoSeguridad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long usuarioId;

    @Column(nullable = false, length = 40)
    private String tipo;

    @Column(length = 255)
    private String detalle;

    @Column(nullable = false)
    private LocalDateTime fecha;

    protected EventoSeguridad() {
    }

    public EventoSeguridad(String tipo, Long usuarioId, String detalle) {
        this.tipo = tipo;
        this.usuarioId = usuarioId;
        this.detalle = detalle == null || detalle.length() <= 255 ? detalle : detalle.substring(0, 255);
        this.fecha = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Long getUsuarioId() { return usuarioId; }
    public String getTipo() { return tipo; }
    public String getDetalle() { return detalle; }
    public LocalDateTime getFecha() { return fecha; }
}
