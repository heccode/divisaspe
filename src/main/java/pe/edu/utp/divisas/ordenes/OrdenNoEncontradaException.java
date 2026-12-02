package pe.edu.utp.divisas.ordenes;

public class OrdenNoEncontradaException extends RuntimeException {

    public OrdenNoEncontradaException(String id) {
        super("No existe la orden " + id + ".");
    }
}
