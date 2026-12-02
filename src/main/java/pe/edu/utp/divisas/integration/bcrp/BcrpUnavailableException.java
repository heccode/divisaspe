package pe.edu.utp.divisas.integration.bcrp;

import pe.edu.utp.divisas.mercado.ProveedorNoDisponibleException;

public class BcrpUnavailableException extends ProveedorNoDisponibleException {

    public BcrpUnavailableException(String message) {
        super(message);
    }

    public BcrpUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
