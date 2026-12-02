package pe.edu.utp.divisas.cotizaciones;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import pe.edu.utp.divisas.divisas.Moneda;

// Cotizacion con condiciones monetarias fijadas al emitirse. Solo cambia su estado; los importes no se recalculan.
@Entity
@Table(name = "cotizaciones", indexes = {
        @Index(name = "idx_cotizaciones_usuario", columnList = "usuarioId,fechaEmision"),
        @Index(name = "idx_cotizaciones_vencimiento", columnList = "estado,fechaVencimiento")})
public class Cotizacion {

    @Id
    @Column(length = 36, updatable = false)
    private String id;

    @Column(nullable = false, updatable = false)
    private Long usuarioId;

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

    @Column(nullable = false, precision = 19, scale = 2, updatable = false)
    private BigDecimal importeReferencial;

    @Column(nullable = false, length = 40, updatable = false)
    private String fuente;

    @Column(nullable = false, updatable = false)
    private LocalDate fechaReferencia;

    @Column(nullable = false, length = 20, updatable = false)
    private String origenDato;

    @Column(length = 255, updatable = false)
    private String advertencia;

    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaEmision;

    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaVencimiento;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private EstadoCotizacion estado;

    @Column(nullable = false)
    private LocalDateTime fechaCambioEstado;

    protected Cotizacion() {
    }

    public Cotizacion(String id, Long usuarioId, DesgloseCotizacion d, ReferenciaCambiaria referencia,
                      LocalDateTime fechaEmision, LocalDateTime fechaVencimiento) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.monedaOrigen = d.monedaOrigen();
        this.monedaDestino = d.monedaDestino();
        this.importeOrigen = d.importeOrigen();
        this.tasaOficial = d.tasaOficial();
        this.tasaOfrecida = d.tasaOfrecida();
        this.margenPct = d.margenPct();
        this.comision = d.comision();
        this.importeNeto = d.importeNeto();
        this.importeFinal = d.importeFinal();
        this.importeReferencial = d.importeReferencial();
        this.fuente = referencia.oficial().fuente();
        this.fechaReferencia = referencia.oficial().fechaReferencia();
        this.origenDato = referencia.origenDato();
        this.advertencia = referencia.aviso() == null ? null : recortar(referencia.aviso());
        this.fechaEmision = fechaEmision;
        this.fechaVencimiento = fechaVencimiento;
        this.estado = EstadoCotizacion.VIGENTE;
        this.fechaCambioEstado = fechaEmision;
    }

    private static String recortar(String texto) {
        return texto.length() <= 255 ? texto : texto.substring(0, 255);
    }

    public boolean vencidaEn(LocalDateTime ahora) {
        return !fechaVencimiento.isAfter(ahora);
    }

    public CondicionesCotizacion condiciones() {
        return new CondicionesCotizacion(id, usuarioId, monedaOrigen, monedaDestino, importeOrigen, tasaOficial,
                tasaOfrecida, margenPct, comision, importeNeto, importeFinal, fuente, fechaReferencia, fechaVencimiento);
    }

    public String getId() { return id; }
    public Long getUsuarioId() { return usuarioId; }
    public Moneda getMonedaOrigen() { return monedaOrigen; }
    public Moneda getMonedaDestino() { return monedaDestino; }
    public BigDecimal getImporteOrigen() { return importeOrigen; }
    public BigDecimal getTasaOficial() { return tasaOficial; }
    public BigDecimal getTasaOfrecida() { return tasaOfrecida; }
    public BigDecimal getMargenPct() { return margenPct; }
    public BigDecimal getComision() { return comision; }
    public BigDecimal getImporteNeto() { return importeNeto; }
    public BigDecimal getImporteFinal() { return importeFinal; }
    public BigDecimal getImporteReferencial() { return importeReferencial; }
    public String getFuente() { return fuente; }
    public LocalDate getFechaReferencia() { return fechaReferencia; }
    public String getOrigenDato() { return origenDato; }
    public String getAdvertencia() { return advertencia; }
    public LocalDateTime getFechaEmision() { return fechaEmision; }
    public LocalDateTime getFechaVencimiento() { return fechaVencimiento; }
    public EstadoCotizacion getEstado() { return estado; }
    public LocalDateTime getFechaCambioEstado() { return fechaCambioEstado; }
}
