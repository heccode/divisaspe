package pe.edu.utp.divisas.precios;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import pe.edu.utp.divisas.divisas.Moneda;

// Politica vigente de la casa de cambio simulada: una sola fila que el administrador actualiza.
@Entity
@Table(name = "politica_precios")
public class PoliticaPrecios {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, precision = 7, scale = 4)
    private BigDecimal margenCompraPct;

    @Column(nullable = false, precision = 7, scale = 4)
    private BigDecimal margenVentaPct;

    @Column(nullable = false, precision = 7, scale = 4)
    private BigDecimal comisionPct;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal comisionMinimaUsd;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal comisionMinimaPen;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal limiteMinimoUsd;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal limiteMaximoUsd;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal limiteMinimoPen;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal limiteMaximoPen;

    private Long actualizadoPor;

    @Column(nullable = false)
    private LocalDateTime actualizadoEn;

    protected PoliticaPrecios() {
    }

    public PoliticaPrecios(ValoresPolitica v, Long actualizadoPor) {
        aplicar(v, actualizadoPor);
    }

    public void aplicar(ValoresPolitica v, Long actualizadoPor) {
        this.margenCompraPct = v.margenCompraPct();
        this.margenVentaPct = v.margenVentaPct();
        this.comisionPct = v.comisionPct();
        this.comisionMinimaUsd = v.comisionMinimaUsd();
        this.comisionMinimaPen = v.comisionMinimaPen();
        this.limiteMinimoUsd = v.limiteMinimoUsd();
        this.limiteMaximoUsd = v.limiteMaximoUsd();
        this.limiteMinimoPen = v.limiteMinimoPen();
        this.limiteMaximoPen = v.limiteMaximoPen();
        this.actualizadoPor = actualizadoPor;
    }

    @PrePersist
    @PreUpdate
    void alGuardar() {
        actualizadoEn = LocalDateTime.now();
    }

    public BigDecimal comisionMinima(Moneda moneda) {
        return moneda == Moneda.USD ? comisionMinimaUsd : comisionMinimaPen;
    }

    public BigDecimal limiteMinimo(Moneda moneda) {
        return moneda == Moneda.USD ? limiteMinimoUsd : limiteMinimoPen;
    }

    public BigDecimal limiteMaximo(Moneda moneda) {
        return moneda == Moneda.USD ? limiteMaximoUsd : limiteMaximoPen;
    }

    public ValoresPolitica valores() {
        return new ValoresPolitica(margenCompraPct, margenVentaPct, comisionPct, comisionMinimaUsd, comisionMinimaPen,
                limiteMinimoUsd, limiteMaximoUsd, limiteMinimoPen, limiteMaximoPen);
    }

    public BigDecimal getMargenCompraPct() { return margenCompraPct; }
    public BigDecimal getMargenVentaPct() { return margenVentaPct; }
    public BigDecimal getComisionPct() { return comisionPct; }
    public Long getActualizadoPor() { return actualizadoPor; }
    public LocalDateTime getActualizadoEn() { return actualizadoEn; }
}
