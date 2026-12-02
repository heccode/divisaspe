package pe.edu.utp.divisas.ordenes;

public class InstruccionesNoGeneradasException extends RuntimeException {

    public InstruccionesNoGeneradasException() {
        super("Primero genera las instrucciones de pago de la orden.");
    }
}
