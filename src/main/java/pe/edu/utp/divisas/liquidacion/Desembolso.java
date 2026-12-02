package pe.edu.utp.divisas.liquidacion;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import pe.edu.utp.divisas.divisas.Moneda;

// Desembolso simulado. Como en los pagos, solo uno exitoso por orden (ordenCompletadaId unico).
@Entity
@Table(name = "desembolsos_simulados",
        indexes = @Index(name = "idx_desembolsos_orden", columnList = "ordenId,fecha"),
        uniqueConstraints = @UniqueConstraint(name = "uk_desembolso_exitoso_orden", columnNames = "ordenCompletadaId"))
public class Desembolso {

    @Id
    @Column(length = 36, updatable = false)
    private String id;

    @Column(nullable = false, length = 36, updatable = false)
    private String ordenId;

    @Column(length = 36, updatable = false)
    private String ordenCompletadaId;

    @Column(nullable = false, updatable = false)
    private Long usuarioId;

    @Column(nullable = false, precision = 19, scale = 2, updatable = false)
    private BigDecimal importe;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 3, updatable = false)
    private Moneda moneda;

    @Column(nullable = false, length = 120, updatable = false)
    private String destino;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10, updatable = false)
    private EstadoDesembolso estado;

    @Column(length = 40, updatable = false)
    private String referencia;

    @Column(length = 160, updatable = false)
    private String motivo;

    @Column(nullable = false, updatable = false)
    private LocalDateTime fecha;

    protected Desembolso() {
    }

    public Desembolso(String id, String ordenId, Long usuarioId, BigDecimal importe, Moneda moneda, String destino,
                      EstadoDesembolso estado, String referencia, String motivo, LocalDateTime fecha) {
        this.id = id;
        this.ordenId = ordenId;
        this.ordenCompletadaId = estado == EstadoDesembolso.EXITOSO ? ordenId : null;
        this.usuarioId = usuarioId;
        this.importe = importe;
        this.moneda = moneda;
        this.destino = destino;
        this.estado = estado;
        this.referencia = referencia;
        this.motivo = motivo;
        this.fecha = fecha;
    }

    public String getId() { return id; }
    public String getOrdenId() { return ordenId; }
    public Long getUsuarioId() { return usuarioId; }
    public BigDecimal getImporte() { return importe; }
    public Moneda getMoneda() { return moneda; }
    public String getDestino() { return destino; }
    public EstadoDesembolso getEstado() { return estado; }
    public String getReferencia() { return referencia; }
    public String getMotivo() { return motivo; }
    public LocalDateTime getFecha() { return fecha; }
}
