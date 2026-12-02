package pe.edu.utp.divisas.seguridad;

import pe.edu.utp.divisas.usuarios.EstadoCuenta;

public class CuentaNoDisponibleException extends RuntimeException {

    private final EstadoCuenta estado;

    public CuentaNoDisponibleException(EstadoCuenta estado) {
        super(estado == EstadoCuenta.BLOQUEADA
                ? "Tu cuenta está bloqueada. Comunícate con soporte."
                : "Tu cuenta está inactiva. Comunícate con soporte para reactivarla.");
        this.estado = estado;
    }

    public EstadoCuenta getEstado() {
        return estado;
    }
}
