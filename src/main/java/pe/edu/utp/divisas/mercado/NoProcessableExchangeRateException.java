package pe.edu.utp.divisas.mercado;

public class NoProcessableExchangeRateException extends RuntimeException {

    public NoProcessableExchangeRateException(String message) {
        super(message);
    }
}
