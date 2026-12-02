package pe.edu.utp.divisas.bancos;

public class CuentaBancariaInvalidaException extends RuntimeException {

    public CuentaBancariaInvalidaException(String mensaje) {
        super(mensaje);
    }
}
