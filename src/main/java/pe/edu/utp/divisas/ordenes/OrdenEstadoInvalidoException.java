package pe.edu.utp.divisas.ordenes;

// La orden no esta en un estado que permita la accion pedida.
public class OrdenEstadoInvalidoException extends RuntimeException {

    private final EstadoOrden estado;

    public OrdenEstadoInvalidoException(EstadoOrden estado, String accion) {
        super(switch (estado) {
            case VENCIDA -> "La orden venció por falta de pago y no se puede " + accion + ".";
            case CANCELADA -> "La orden ya fue cancelada y no se puede " + accion + ".";
            case COMPLETADA -> "La orden ya se completó y no se puede " + accion + ".";
            case PAGO_CONFIRMADO -> "La orden ya tiene el pago confirmado y no se puede " + accion + ".";
            default -> "La orden no se puede " + accion + " en su estado actual.";
        });
        this.estado = estado;
    }

    public String codigo() {
        return switch (estado) {
            case VENCIDA -> "ORDEN_VENCIDA";
            case CANCELADA -> "ORDEN_CANCELADA";
            default -> "ORDEN_ESTADO_INVALIDO";
        };
    }
}
