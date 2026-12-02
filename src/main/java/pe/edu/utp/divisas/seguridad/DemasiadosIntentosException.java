package pe.edu.utp.divisas.seguridad;

public class DemasiadosIntentosException extends RuntimeException {

    public DemasiadosIntentosException(long minutos) {
        super("Demasiados intentos fallidos. Vuelve a intentarlo en " + minutos + (minutos == 1 ? " minuto." : " minutos."));
    }
}
