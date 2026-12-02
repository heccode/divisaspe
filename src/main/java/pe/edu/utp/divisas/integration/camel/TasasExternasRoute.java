package pe.edu.utp.divisas.integration.camel;

import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;
import pe.edu.utp.divisas.integration.bcrp.BcrpTipoCambioAdapter;
import pe.edu.utp.divisas.integration.treasury.TreasuryNoDisponibleException;
import pe.edu.utp.divisas.integration.treasury.TreasuryTasasAdapter;
import pe.edu.utp.divisas.mercado.FuenteTasa;

// Mediacion de las consultas de series de tasas: elige el adaptador segun la fuente y reintenta al Tesoro.
@Component
public class TasasExternasRoute extends RouteBuilder {

    public static final String ENDPOINT = "direct:tasasSerie";
    public static final String CABECERA_FUENTE = "fuenteTasa";

    private final BcrpTipoCambioAdapter bcrp;
    private final TreasuryTasasAdapter tesoro;

    public TasasExternasRoute(BcrpTipoCambioAdapter bcrp, TreasuryTasasAdapter tesoro) {
        this.bcrp = bcrp;
        this.tesoro = tesoro;
    }

    @Override
    public void configure() {
        // BCRPData ya reintenta dentro de su adaptador; Treasury se reintenta aqui.
        onException(TreasuryNoDisponibleException.class)
                .maximumRedeliveries(2)
                .redeliveryDelay(400)
                .logRetryAttempted(true);

        from(ENDPOINT)
                .routeId("tasas-serie")
                .choice()
                    .when(header(CABECERA_FUENTE).isEqualTo(FuenteTasa.BCRP.name()))
                        .bean(bcrp, "obtenerSerie")
                    .when(header(CABECERA_FUENTE).isEqualTo(FuenteTasa.TESORO_EEUU.name()))
                        .bean(tesoro, "obtenerSerie")
                    .otherwise()
                        .throwException(new IllegalArgumentException("Fuente de tasas no soportada"))
                .end();
    }
}
