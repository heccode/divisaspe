package pe.edu.utp.divisas.pagos;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import pe.edu.utp.divisas.divisas.Moneda;

public record InstruccionPagoResponse(
        String referencia,
        String beneficiario,
        String banco,
        String cuenta,
        String cci,
        String concepto,
        BigDecimal importe,
        Moneda moneda,
        LocalDateTime fechaEmision,
        LocalDateTime fechaVencimiento,
        String aviso) {

    public static final String AVISO =
            "SIMULACIÓN ACADÉMICA: estos datos son ficticios. No transfieras dinero real ni uses una cuenta bancaria real.";

    static InstruccionPagoResponse desde(InstruccionPago i) {
        return new InstruccionPagoResponse(i.getReferencia(), i.getBeneficiario(), i.getBanco(), i.getCuenta(),
                i.getCci(), i.getConcepto(), i.getImporte(), i.getMoneda(), i.getFechaEmision(),
                i.getFechaVencimiento(), AVISO);
    }
}
