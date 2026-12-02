package pe.edu.utp.divisas.cotizaciones;

public class CotizacionNoEncontradaException extends RuntimeException {

    public CotizacionNoEncontradaException(String id) {
        super("No existe la cotizacion " + id + ".");
    }
}
