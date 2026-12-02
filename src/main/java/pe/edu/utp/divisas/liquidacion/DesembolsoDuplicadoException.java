package pe.edu.utp.divisas.liquidacion;

public class DesembolsoDuplicadoException extends RuntimeException {

    public DesembolsoDuplicadoException() {
        super("Esta orden ya fue desembolsada.");
    }
}
