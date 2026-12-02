package pe.edu.utp.divisas.seguridad;

public class TokenInvalidoException extends RuntimeException {

    public TokenInvalidoException() {
        super("El enlace no es válido o ya venció. Solicita uno nuevo.");
    }
}
