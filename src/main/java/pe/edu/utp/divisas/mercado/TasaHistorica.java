package pe.edu.utp.divisas.mercado;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "tasas_historicas",
        uniqueConstraints = @UniqueConstraint(name = "uk_tasa_fuente_fecha", columnNames = {"fuente", "fecha"}),
        indexes = @Index(name = "idx_tasa_fecha", columnList = "fecha"))
public class TasaHistorica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FuenteTasa fuente;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(precision = 19, scale = 6)
    private BigDecimal compra;

    @Column(precision = 19, scale = 6)
    private BigDecimal venta;

    @Column(precision = 19, scale = 6)
    private BigDecimal tasaUnica;

    @Column(nullable = false)
    private LocalDateTime obtenidaEn;

    protected TasaHistorica() {
    }

    public TasaHistorica(TasaOficial tasa) {
        this.fuente = tasa.fuente();
        this.fecha = tasa.fecha();
        actualizar(tasa);
    }

    // Devuelve true si algun valor cambio respecto de lo almacenado.
    boolean actualizar(TasaOficial tasa) {
        boolean cambio = !mismoValor(compra, tasa.compra()) || !mismoValor(venta, tasa.venta())
                || !mismoValor(tasaUnica, tasa.tasaUnica());
        compra = tasa.compra();
        venta = tasa.venta();
        tasaUnica = tasa.tasaUnica();
        return cambio;
    }

    private static boolean mismoValor(BigDecimal a, BigDecimal b) {
        return a == null ? b == null : b != null && a.compareTo(b) == 0;
    }

    @PrePersist
    @PreUpdate
    void alGuardar() {
        obtenidaEn = LocalDateTime.now();
    }

    public TasaOficial aTasaOficial() {
        return new TasaOficial(fuente, fecha, compra, venta, tasaUnica);
    }

    public Long getId() { return id; }
    public FuenteTasa getFuente() { return fuente; }
    public LocalDate getFecha() { return fecha; }
    public LocalDateTime getObtenidaEn() { return obtenidaEn; }
}
