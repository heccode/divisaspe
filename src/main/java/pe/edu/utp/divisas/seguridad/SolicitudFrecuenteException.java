package pe.edu.utp.divisas.seguridad;

public class SolicitudFrecuenteException extends RuntimeException {

    public SolicitudFrecuenteException(long segundos) {
        super("Ya enviamos un enlace hace poco. Espera " + segundos + " segundos antes de pedir otro.");
    }
}
