package pe.edu.utp.divisas.ordenes;

public class CuentaNoVerificadaException extends RuntimeException {

    public CuentaNoVerificadaException() {
        super("Verifica tu correo electrónico para crear órdenes de cambio.");
    }
}
