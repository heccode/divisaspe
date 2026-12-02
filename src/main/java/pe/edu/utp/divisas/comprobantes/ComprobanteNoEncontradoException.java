package pe.edu.utp.divisas.comprobantes;

public class ComprobanteNoEncontradoException extends RuntimeException {

    public ComprobanteNoEncontradoException() {
        super("La orden no tiene comprobante: solo se emite al completarse.");
    }
}
