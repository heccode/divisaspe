package pe.edu.utp.divisas.bancos;

import java.time.LocalDateTime;
import pe.edu.utp.divisas.divisas.Moneda;

public record CuentaBancariaResponse(
        Long id,
        FlujoCuenta flujo,
        Moneda moneda,
        BancoResponse banco,
        String numeroCuenta,
        String cci,
        String titular,
        LocalDateTime fechaRegistro) {
}
