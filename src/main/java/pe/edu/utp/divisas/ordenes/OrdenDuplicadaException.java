package pe.edu.utp.divisas.ordenes;

public class OrdenDuplicadaException extends RuntimeException {

    public OrdenDuplicadaException() {
        super("Ya existe una orden creada con esta cotización.");
    }
}
