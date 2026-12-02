package pe.edu.utp.divisas.usuarios;

import pe.edu.utp.divisas.divisas.Moneda;

public record PreferenciasResponse(
        Moneda monedaOrigen,
        Moneda monedaDestino,
        boolean notificarOperaciones,
        boolean notificarTipoCambio) {
}
