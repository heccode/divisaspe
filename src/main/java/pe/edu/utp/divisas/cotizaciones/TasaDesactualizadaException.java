package pe.edu.utp.divisas.cotizaciones;

public class TasaDesactualizadaException extends RuntimeException {

    public TasaDesactualizadaException(String detalle) {
        super("No se puede emitir una cotizacion con una tasa desactualizada. " + (detalle == null ? "" : detalle));
    }
}
