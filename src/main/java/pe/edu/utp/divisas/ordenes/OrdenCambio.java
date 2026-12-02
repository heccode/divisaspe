package pe.edu.utp.divisas.ordenes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import pe.edu.utp.divisas.cotizaciones.CondicionesCotizacion;
import pe.edu.utp.divisas.divisas.Moneda;

// Orden de cambio: copia las condiciones de la cotizacion aceptada y solo cambia de estado. Una cotizacion, una orden.
@Entity
@Table(name = "ordenes_cambio",
        indexes = {@Index(name = "idx_ordenes_usuario", columnList = "usuarioId,fechaCreacion"),
                @Index(name = "idx_ordenes_vencimiento", columnList = "estado,fechaVencimientoPago")},
        uniqueConstraints = @UniqueConstraint(name = "uk_orden_cotizacion", columnNames = "cotizacionId"))
public class OrdenCambio {

    @Id
    @Column(length = 36, updatable = false)
    private String id;

    @Column(nullable = false, length = 36, updatable = false)
    private String cotizacionId;

    @Column(nullable = false, updatable = false)
    private Long usuarioId;

    @Column(nullable = false, updatable = false)
    private Long cuentaOrigenId;

    @Column(nullable = false, updatable = false)
    private Long cuentaDestinoId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 3, updatable = false)
    private Moneda monedaOrigen;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 3, updatable = false)
    private Moneda monedaDestino;

    @Column(nullable = false, precision = 19, scale = 2, updatable = false)
    private BigDecimal importeOrigen;

    @Column(nullable = false, precision = 19, scale = 6, updatable = false)
    private BigDecimal tasaOficial;

    @Column(nullable = false, precision = 19, scale = 6, updatable = false)
    private BigDecimal tasaOfrecida;

    @Column(nullable = false, precision = 7, scale = 4, updatable = false)
    private BigDecimal margenPct;

    @Column(nullable = false, precision = 19, scale = 2, updatable = false)
    private BigDecimal comision;

    @Column(nullable = false, precision = 19, scale = 2, updatable = false)
    private BigDecimal importeNeto;

    @Column(nullable = false, precision = 19, scale = 2, updatable = false)
    private BigDecimal importeFinal;

    @Column(nullable = false, length = 40, updatable = false)
    private String fuente;

    @Column(nullable = false, updatable = false)
    private LocalDate fechaReferencia;

    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaVencimientoPago;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private EstadoOrden estado;

    @Column(nullable = false)
    private LocalDateTime fechaCambioEstado;

    protected OrdenCambio() {
    }

    public OrdenCambio(String id, CondicionesCotizacion c, Long cuentaOrigenId, Long cuentaDestinoId,
                       LocalDateTime fechaCreacion, LocalDateTime fechaVencimientoPago) {
        this.id = id;
        this.cotizacionId = c.cotizacionId();
        this.usuarioId = c.usuarioId();
        this.cuentaOrigenId = cuentaOrigenId;
        this.cuentaDestinoId = cuentaDestinoId;
        this.monedaOrigen = c.monedaOrigen();
        this.monedaDestino = c.monedaDestino();
        this.importeOrigen = c.importeOrigen();
        this.tasaOficial = c.tasaOficial();
        this.tasaOfrecida = c.tasaOfrecida();
        this.margenPct = c.margenPct();
        this.comision = c.comision();
        this.importeNeto = c.importeNeto();
        this.importeFinal = c.importeFinal();
        this.fuente = c.fuente();
        this.fechaReferencia = c.fechaReferencia();
        this.fechaCreacion = fechaCreacion;
        this.fechaVencimientoPago = fechaVencimientoPago;
        this.estado = EstadoOrden.PENDIENTE_PAGO;
        this.fechaCambioEstado = fechaCreacion;
    }

    public boolean pagoVencidoEn(LocalDateTime ahora) {
        return !fechaVencimientoPago.isAfter(ahora);
    }

    public String getId() { return id; }
    public String getCotizacionId() { return cotizacionId; }
    public Long getUsuarioId() { return usuarioId; }
    public Long getCuentaOrigenId() { return cuentaOrigenId; }
    public Long getCuentaDestinoId() { return cuentaDestinoId; }
    public Moneda getMonedaOrigen() { return monedaOrigen; }
    public Moneda getMonedaDestino() { return monedaDestino; }
    public BigDecimal getImporteOrigen() { return importeOrigen; }
    public BigDecimal getTasaOficial() { return tasaOficial; }
    public BigDecimal getTasaOfrecida() { return tasaOfrecida; }
    public BigDecimal getMargenPct() { return margenPct; }
    public BigDecimal getComision() { return comision; }
    public BigDecimal getImporteNeto() { return importeNeto; }
    public BigDecimal getImporteFinal() { return importeFinal; }
    public String getFuente() { return fuente; }
    public LocalDate getFechaReferencia() { return fechaReferencia; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public LocalDateTime getFechaVencimientoPago() { return fechaVencimientoPago; }
    public EstadoOrden getEstado() { return estado; }
    public LocalDateTime getFechaCambioEstado() { return fechaCambioEstado; }
}
