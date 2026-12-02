package pe.edu.utp.divisas.pagos;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import pe.edu.utp.divisas.divisas.Moneda;

// Instrucciones de pago ficticias de una orden: una por orden.
@Entity
@Table(name = "instrucciones_pago", uniqueConstraints = @UniqueConstraint(name = "uk_instruccion_orden", columnNames = "ordenId"))
public class InstruccionPago {

    @Id
    @Column(length = 36, updatable = false)
    private String id;

    @Column(nullable = false, length = 36, updatable = false)
    private String ordenId;

    @Column(nullable = false, updatable = false)
    private Long usuarioId;

    @Column(nullable = false, length = 40, updatable = false)
    private String referencia;

    @Column(nullable = false, length = 80, updatable = false)
    private String beneficiario;

    @Column(nullable = false, length = 60, updatable = false)
    private String banco;

    @Column(nullable = false, length = 40, updatable = false)
    private String cuenta;

    @Column(nullable = false, length = 40, updatable = false)
    private String cci;

    @Column(nullable = false, length = 120, updatable = false)
    private String concepto;

    @Column(nullable = false, precision = 19, scale = 2, updatable = false)
    private BigDecimal importe;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 3, updatable = false)
    private Moneda moneda;

    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaEmision;

    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaVencimiento;

    protected InstruccionPago() {
    }

    public InstruccionPago(String id, String ordenId, Long usuarioId, DatosInstruccion d, BigDecimal importe,
                           Moneda moneda, LocalDateTime fechaEmision, LocalDateTime fechaVencimiento) {
        this.id = id;
        this.ordenId = ordenId;
        this.usuarioId = usuarioId;
        this.referencia = d.referencia();
        this.beneficiario = d.beneficiario();
        this.banco = d.banco();
        this.cuenta = d.cuenta();
        this.cci = d.cci();
        this.concepto = d.concepto();
        this.importe = importe;
        this.moneda = moneda;
        this.fechaEmision = fechaEmision;
        this.fechaVencimiento = fechaVencimiento;
    }

    public String getId() { return id; }
    public String getOrdenId() { return ordenId; }
    public Long getUsuarioId() { return usuarioId; }
    public String getReferencia() { return referencia; }
    public String getBeneficiario() { return beneficiario; }
    public String getBanco() { return banco; }
    public String getCuenta() { return cuenta; }
    public String getCci() { return cci; }
    public String getConcepto() { return concepto; }
    public BigDecimal getImporte() { return importe; }
    public Moneda getMoneda() { return moneda; }
    public LocalDateTime getFechaEmision() { return fechaEmision; }
    public LocalDateTime getFechaVencimiento() { return fechaVencimiento; }
}
