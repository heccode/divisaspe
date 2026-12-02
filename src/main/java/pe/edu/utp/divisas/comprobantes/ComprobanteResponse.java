package pe.edu.utp.divisas.comprobantes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import pe.edu.utp.divisas.divisas.Moneda;

public record ComprobanteResponse(
        String id,
        String numero,
        String ordenId,
        Moneda monedaOrigen,
        BigDecimal importeOrigen,
        BigDecimal comision,
        BigDecimal importeNeto,
        BigDecimal tasaOfrecida,
        Moneda monedaDestino,
        BigDecimal importeDestino,
        String cuentaOrigen,
        String cuentaDestino,
        String referenciaPago,
        String referenciaDesembolso,
        LocalDateTime fechaEmision,
        String aviso) {

    public static final String AVISO =
            "SIMULACIÓN ACADÉMICA: este comprobante no tiene validez tributaria ni financiera. No se movió dinero real.";

    static ComprobanteResponse desde(Comprobante c) {
        return new ComprobanteResponse(c.getId(), c.getNumero(), c.getOrdenId(), c.getMonedaOrigen(),
                c.getImporteOrigen(), c.getComision(), c.getImporteNeto(), c.getTasaOfrecida(), c.getMonedaDestino(),
                c.getImporteDestino(), c.getCuentaOrigen(), c.getCuentaDestino(), c.getReferenciaPago(),
                c.getReferenciaDesembolso(), c.getFechaEmision(), AVISO);
    }
}
