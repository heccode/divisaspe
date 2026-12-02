package pe.edu.utp.divisas.integration.treasury;

import pe.edu.utp.divisas.mercado.ProveedorNoDisponibleException;

public class TreasuryNoDisponibleException extends ProveedorNoDisponibleException {

    public TreasuryNoDisponibleException(String message) {
        super(message);
    }

    public TreasuryNoDisponibleException(String message, Throwable cause) {
        super(message, cause);
    }
}
