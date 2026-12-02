package pe.edu.utp.divisas.pagos;

public class PagoDuplicadoException extends RuntimeException {

    public PagoDuplicadoException() {
        super("Esta orden ya tiene un pago confirmado.");
    }
}
