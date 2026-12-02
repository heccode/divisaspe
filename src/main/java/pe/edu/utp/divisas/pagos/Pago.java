package pe.edu.utp.divisas.pagos;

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

// Intento de pago simulado. Una orden puede tener varios rechazados, pero un solo pago confirmado:
// ordenConfirmadaId solo se llena en el confirmado y es unico.
@Entity
@Table(name = "pagos_simulados",
        indexes = @Index(name = "idx_pagos_orden", columnList = "ordenId,fecha"),
        uniqueConstraints = @UniqueConstraint(name = "uk_pago_confirmado_orden", columnNames = "ordenConfirmadaId"))
public class Pago {

    @Id
    @Column(length = 36, updatable = false)
    private String id;

    @Column(nullable = false, length = 36, updatable = false)
    private String ordenId;

    @Column(length = 36, updatable = false)
    private String ordenConfirmadaId;

    @Column(nullable = false, updatable = false)
    private Long usuarioId;

    @Column(nullable = false, precision = 19, scale = 2, updatable = false)
    private BigDecimal importe;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 3, updatable = false)
    private Moneda moneda;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10, updatable = false)
    private EstadoPago estado;

    @Column(length = 40, updatable = false)
    private String referencia;

    @Column(length = 40, updatable = false)
    private String referenciaInstruccion;

    @Column(length = 160, updatable = false)
    private String motivo;

    @Column(nullable = false, updatable = false)
    private LocalDateTime fecha;

    protected Pago() {
    }

    public Pago(String id, String ordenId, Long usuarioId, BigDecimal importe, Moneda moneda, EstadoPago estado,
                String referencia, String referenciaInstruccion, String motivo, LocalDateTime fecha) {
        this.id = id;
        this.ordenId = ordenId;
        this.ordenConfirmadaId = estado == EstadoPago.CONFIRMADO ? ordenId : null;
        this.usuarioId = usuarioId;
        this.importe = importe;
        this.moneda = moneda;
        this.estado = estado;
        this.referencia = referencia;
        this.referenciaInstruccion = referenciaInstruccion;
        this.motivo = motivo;
        this.fecha = fecha;
    }

    public String getId() { return id; }
    public String getOrdenId() { return ordenId; }
    public Long getUsuarioId() { return usuarioId; }
    public BigDecimal getImporte() { return importe; }
    public Moneda getMoneda() { return moneda; }
    public EstadoPago getEstado() { return estado; }
    public String getReferencia() { return referencia; }
    public String getReferenciaInstruccion() { return referenciaInstruccion; }
    public String getMotivo() { return motivo; }
    public LocalDateTime getFecha() { return fecha; }
}
