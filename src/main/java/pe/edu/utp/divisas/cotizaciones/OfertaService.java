package pe.edu.utp.divisas.cotizaciones;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import pe.edu.utp.divisas.divisas.Moneda;
import pe.edu.utp.divisas.divisas.ValidacionService;
import pe.edu.utp.divisas.mercado.TipoCambio;
import pe.edu.utp.divisas.precios.LimitesOperativosService;
import pe.edu.utp.divisas.precios.MargenService;
import pe.edu.utp.divisas.precios.PoliticaPrecios;
import pe.edu.utp.divisas.precios.PoliticaPreciosService;
import pe.edu.utp.divisas.precios.TasaOfrecida;

// Oferta de la casa de cambio: tasa oficial (BCRPData) + margen + comision, con limites por operacion.
// Es una vista previa: no se guarda ni tiene vigencia (para eso esta la cotizacion emitida).
@Service
public class OfertaService {

    private final ValidacionService validacionService;
    private final PoliticaPreciosService politicaService;
    private final LimitesOperativosService limites;
    private final ReferenciaCambiariaService referenciaService;
    private final CalculoCotizacionService calculo;
    private final MargenService margenService;
    private final Clock reloj;

    public OfertaService(ValidacionService validacionService, PoliticaPreciosService politicaService,
                         LimitesOperativosService limites, ReferenciaCambiariaService referenciaService,
                         CalculoCotizacionService calculo, MargenService margenService, Clock reloj) {
        this.validacionService = validacionService;
        this.politicaService = politicaService;
        this.limites = limites;
        this.referenciaService = referenciaService;
        this.calculo = calculo;
        this.margenService = margenService;
        this.reloj = reloj;
    }

    public OfertaResponse cotizar(CotizacionRequest request) {
        validacionService.validarMonto(request.monto());
        validacionService.validarParMonedas(request.monedaOrigen(), request.monedaDestino());
        PoliticaPrecios politica = politicaService.vigente();
        BigDecimal monto = request.monto().setScale(2, RoundingMode.HALF_UP);
        limites.validar(request.monedaOrigen(), monto, politica);

        ReferenciaCambiaria referencia = referenciaService.obtener();
        TipoCambio oficial = referencia.oficial();
        DesgloseCotizacion d = calculo.calcular(monto, request.monedaOrigen(), request.monedaDestino(),
                oficial, politica);
        return new OfertaResponse(
                d.importeOrigen(), d.monedaOrigen(), d.monedaDestino(), d.tasaOficial(), d.tasaOfrecida(),
                d.margenPct(), d.comision(), d.importeFinal(), d.importeReferencial(), d.diferenciaVsReferencial(),
                oficial.fuente(), oficial.fechaReferencia(), referencia.origenDato(), referencia.desactualizada(),
                referencia.aviso(), LocalDateTime.now(reloj), OfertaResponse.MENSAJE);
    }

    public TasasOfrecidasResponse tasasOfrecidas() {
        PoliticaPrecios politica = politicaService.vigente();
        ReferenciaCambiaria referencia = referenciaService.obtener();
        TipoCambio oficial = referencia.oficial();
        TasaOfrecida ofrecida = margenService.aplicar(oficial, politica);
        return new TasasOfrecidasResponse(
                oficial.fuente(), oficial.fechaReferencia(), oficial.compra(), oficial.venta(),
                ofrecida.compra(), ofrecida.venta(), ofrecida.margenCompraPct(), ofrecida.margenVentaPct(),
                politica.getComisionPct(),
                List.of(limite(Moneda.USD, politica), limite(Moneda.PEN, politica)),
                referencia.origenDato(), referencia.desactualizada(), referencia.aviso(), OfertaResponse.MENSAJE);
    }

    private TasasOfrecidasResponse.LimiteMoneda limite(Moneda moneda, PoliticaPrecios politica) {
        return new TasasOfrecidasResponse.LimiteMoneda(moneda, politica.limiteMinimo(moneda),
                politica.limiteMaximo(moneda), politica.comisionMinima(moneda));
    }
}
