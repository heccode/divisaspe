package pe.edu.utp.divisas.usuarios;

public class DatosUsuarioInvalidosException extends RuntimeException {

    public DatosUsuarioInvalidosException(String mensaje) {
        super(mensaje);
    }
}
