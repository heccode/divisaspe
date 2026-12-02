package pe.edu.utp.divisas.precios;

import java.time.LocalDateTime;

public record PoliticaPreciosResponse(ValoresPolitica valores, Long actualizadoPor, LocalDateTime actualizadoEn,
                                      String mensaje) {

    public static final String MENSAJE =
            "Politica de una casa de cambio simulada: margenes, comisiones y limites no representan operaciones reales.";

    public static PoliticaPreciosResponse de(PoliticaPrecios p) {
        return new PoliticaPreciosResponse(p.valores(), p.getActualizadoPor(), p.getActualizadoEn(), MENSAJE);
    }
}
