package pe.edu.utp.divisas.pagos;

import java.math.BigDecimal;
import pe.edu.utp.divisas.divisas.Moneda;

// Contrato para obtener las instrucciones con las que el cliente pagaria una orden. Hoy lo cubre un adaptador
// simulado; una integracion bancaria real puede reemplazarlo sin tocar el flujo de negocio.
public interface ProveedorInstruccionesPago {

    DatosInstruccion generar(String ordenId, BigDecimal importe, Moneda moneda);
}
