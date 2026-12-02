package pe.edu.utp.divisas.mercado;

public class TasaNoEncontradaException extends RuntimeException {

    public TasaNoEncontradaException(String message) {
        super(message);
    }
}
