package pe.edu.utp.divisas.seguridad;

public class NoAutenticadoException extends RuntimeException {

    public NoAutenticadoException() {
        super("Inicia sesion para continuar.");
    }
}
