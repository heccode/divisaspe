package pe.edu.utp.divisas.integration.simulado;

import java.math.BigDecimal;
import java.util.Locale;
import org.springframework.stereotype.Component;
import pe.edu.utp.divisas.divisas.Moneda;
import pe.edu.utp.divisas.pagos.DatosInstruccion;
import pe.edu.utp.divisas.pagos.ProveedorInstruccionesPago;

// Banco ficticio: sus datos no corresponden a ninguna entidad ni cuenta real.
@Component
public class ProveedorInstruccionesSimulado implements ProveedorInstruccionesPago {

    @Override
    public DatosInstruccion generar(String ordenId, BigDecimal importe, Moneda moneda) {
        String codigo = ordenId.replace("-", "").substring(0, 10).toUpperCase(Locale.ROOT);
        String digitos = String.format("%017d", Math.abs(ordenId.hashCode()) % 100_000_000_000_000_000L);
        return new DatosInstruccion(
                "PAGO-SIM-" + codigo,
                "DivisaPE Casa de Cambio Simulada",
                "Banco Simulado (sin existencia real)",
                "SIM-" + digitos.substring(7),
                "000" + digitos,
                "SIMULACION ACADEMICA " + codigo);
    }
}
