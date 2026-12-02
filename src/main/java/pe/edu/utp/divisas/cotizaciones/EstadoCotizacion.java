package pe.edu.utp.divisas.cotizaciones;

public enum EstadoCotizacion {
    VIGENTE,
    ACEPTADA,
    CANCELADA,
    EXPIRADA,
    CONSUMIDA;

    // Estados desde los que una cotizacion todavia puede usarse y, por tanto, vencer.
    public boolean abierta() {
        return this == VIGENTE || this == ACEPTADA;
    }
}
