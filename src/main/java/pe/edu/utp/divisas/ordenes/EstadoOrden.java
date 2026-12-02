package pe.edu.utp.divisas.ordenes;

import java.util.EnumSet;
import java.util.Set;
import java.util.stream.Collectors;

// Maquina de estados de la orden: unica definicion de las transiciones validas.
public enum EstadoOrden {
    PENDIENTE_PAGO,
    PAGO_CONFIRMADO,
    COMPLETADA,
    CANCELADA,
    VENCIDA;

    public Set<EstadoOrden> siguientes() {
        return switch (this) {
            case PENDIENTE_PAGO -> EnumSet.of(PAGO_CONFIRMADO, CANCELADA, VENCIDA);
            case PAGO_CONFIRMADO -> EnumSet.of(COMPLETADA);
            default -> EnumSet.noneOf(EstadoOrden.class);
        };
    }

    // Estados desde los que se puede llegar a este.
    public Set<EstadoOrden> origenes() {
        Set<EstadoOrden> origenes = EnumSet.noneOf(EstadoOrden.class);
        for (EstadoOrden e : values()) {
            if (e.siguientes().contains(this)) {
                origenes.add(e);
            }
        }
        return origenes;
    }

    public boolean admite(EstadoOrden destino) {
        return siguientes().contains(destino);
    }
}
