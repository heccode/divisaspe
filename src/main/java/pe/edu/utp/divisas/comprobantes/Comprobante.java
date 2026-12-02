package pe.edu.utp.divisas.comprobantes;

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

// Comprobante de una orden completada: copia inmutable de lo ocurrido, uno por orden.
@Entity
@Table(name = "comprobantes", uniqueConstraints = {
        @UniqueConstraint(name = "uk_comprobante_orden", columnNames = "ordenId"),
        @UniqueConstraint(name = "uk_comprobante_numero", columnNames = "numero")})
public class Comprobante {

    @Id
    @Column(length = 36, updatable = false)
    private String id;

    @Column(nullable = false, length = 30, updatable = false)
    private String numero;

    @Column(nullable = false, length = 36, updatable = false)
    private String ordenId;

    @Column(nullable = false, updatable = false)
    private Long usuarioId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 3, updatable = false)
    private Moneda monedaOrigen;

    @Column(nullable = false, precision = 19, scale = 2, updatable = false)
    private BigDecimal importeOrigen;

    @Column(nullable = false, precision = 19, scale = 2, updatable = false)
    private BigDecimal comision;

    @Column(nullable = false, precision = 19, scale = 2, updatable = false)
    private BigDecimal importeNeto;

    @Column(nullable = false, precision = 19, scale = 6, updatable = false)
    private BigDecimal tasaOfrecida;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 3, updatable = false)
    private Moneda monedaDestino;

    @Column(nullable = false, precision = 19, scale = 2, updatable = false)
    private BigDecimal importeDestino;

    @Column(nullable = false, length = 160, updatable = false)
    private String cuentaOrigen;

    @Column(nullable = false, length = 160, updatable = false)
    private String cuentaDestino;

    @Column(nullable = false, length = 40, updatable = false)
    private String referenciaPago;

    @Column(nullable = false, length = 40, updatable = false)
    private String referenciaDesembolso;

    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaEmision;

    protected Comprobante() {
    }

    public Comprobante(String id, String numero, DatosComprobante d, LocalDateTime fechaEmision) {
        this.id = id;
        this.numero = numero;
        this.ordenId = d.ordenId();
        this.usuarioId = d.usuarioId();
        this.monedaOrigen = d.monedaOrigen();
        this.importeOrigen = d.importeOrigen();
        this.comision = d.comision();
        this.importeNeto = d.importeNeto();
        this.tasaOfrecida = d.tasaOfrecida();
        this.monedaDestino = d.monedaDestino();
        this.importeDestino = d.importeDestino();
        this.cuentaOrigen = d.cuentaOrigen();
        this.cuentaDestino = d.cuentaDestino();
        this.referenciaPago = d.referenciaPago();
        this.referenciaDesembolso = d.referenciaDesembolso();
        this.fechaEmision = fechaEmision;
    }

    public String getId() { return id; }
    public String getNumero() { return numero; }
    public String getOrdenId() { return ordenId; }
    public Long getUsuarioId() { return usuarioId; }
    public Moneda getMonedaOrigen() { return monedaOrigen; }
    public BigDecimal getImporteOrigen() { return importeOrigen; }
    public BigDecimal getComision() { return comision; }
    public BigDecimal getImporteNeto() { return importeNeto; }
    public BigDecimal getTasaOfrecida() { return tasaOfrecida; }
    public Moneda getMonedaDestino() { return monedaDestino; }
    public BigDecimal getImporteDestino() { return importeDestino; }
    public String getCuentaOrigen() { return cuentaOrigen; }
    public String getCuentaDestino() { return cuentaDestino; }
    public String getReferenciaPago() { return referenciaPago; }
    public String getReferenciaDesembolso() { return referenciaDesembolso; }
    public LocalDateTime getFechaEmision() { return fechaEmision; }
}
