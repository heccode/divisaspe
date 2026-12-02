package pe.edu.utp.divisas.usuarios;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import pe.edu.utp.divisas.divisas.Moneda;

@Entity
@Table(name = "preferencias_usuario")
public class PreferenciaUsuario {

    @Id
    private Long usuarioId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 3)
    private Moneda monedaOrigen;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 3)
    private Moneda monedaDestino;

    @Column(nullable = false)
    private boolean notificarOperaciones;

    @Column(nullable = false)
    private boolean notificarTipoCambio;

    protected PreferenciaUsuario() {
    }

    public PreferenciaUsuario(Long usuarioId) {
        this.usuarioId = usuarioId;
        this.monedaOrigen = Moneda.USD;
        this.monedaDestino = Moneda.PEN;
        this.notificarOperaciones = true;
        this.notificarTipoCambio = false;
    }

    public Moneda getMonedaOrigen() { return monedaOrigen; }
    public Moneda getMonedaDestino() { return monedaDestino; }
    public boolean isNotificarOperaciones() { return notificarOperaciones; }
    public boolean isNotificarTipoCambio() { return notificarTipoCambio; }

    public void actualizar(Moneda origen, Moneda destino, boolean operaciones, boolean tipoCambio) {
        this.monedaOrigen = origen;
        this.monedaDestino = destino;
        this.notificarOperaciones = operaciones;
        this.notificarTipoCambio = tipoCambio;
    }
}
