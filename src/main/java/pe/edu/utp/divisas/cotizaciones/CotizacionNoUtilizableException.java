package pe.edu.utp.divisas.cotizaciones;

// La cotizacion no esta en un estado que permita la accion pedida (vencida, consumida, cancelada, etc.).
public class CotizacionNoUtilizableException extends RuntimeException {

    private final EstadoCotizacion estado;

    public CotizacionNoUtilizableException(EstadoCotizacion estado, String accion) {
        super(mensaje(estado, accion));
        this.estado = estado;
    }

    public String codigo() {
        return switch (estado) {
            case EXPIRADA -> "COTIZACION_VENCIDA";
            case CONSUMIDA -> "COTIZACION_CONSUMIDA";
            case CANCELADA -> "COTIZACION_CANCELADA";
            default -> "COTIZACION_ESTADO_INVALIDO";
        };
    }

    private static String mensaje(EstadoCotizacion estado, String accion) {
        return switch (estado) {
            case EXPIRADA -> "La cotizacion ya vencio y no se puede " + accion + ". Genera una nueva.";
            case CONSUMIDA -> "La cotizacion ya se uso en una orden y no se puede " + accion + ".";
            case CANCELADA -> "La cotizacion fue cancelada y no se puede " + accion + ".";
            case ACEPTADA -> "La cotizacion ya fue aceptada; no se puede " + accion + " de nuevo.";
            default -> "La cotizacion no se puede " + accion + " en su estado actual.";
        };
    }
}
