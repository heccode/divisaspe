package pe.edu.utp.divisas.cotizaciones;

import java.math.BigDecimal;
import org.springframework.stereotype.Service;
import pe.edu.utp.divisas.divisas.ConversionPort;
import pe.edu.utp.divisas.divisas.Moneda;
import pe.edu.utp.divisas.divisas.ResultadoConversion;
import pe.edu.utp.divisas.mercado.TipoCambio;
import pe.edu.utp.divisas.precios.ComisionService;
import pe.edu.utp.divisas.precios.MargenService;
import pe.edu.utp.divisas.precios.PoliticaPrecios;
import pe.edu.utp.divisas.precios.TasaOfrecida;

// Calculo monetario de una oferta: margen, comision y conversion con la formula de S01. Sin efectos laterales.
@Service
public class CalculoCotizacionService {

    private final MargenService margenService;
    private final ComisionService comisionService;
    private final ConversionPort conversionService;

    public CalculoCotizacionService(MargenService margenService, ComisionService comisionService,
                                    ConversionPort conversionService) {
        this.margenService = margenService;
        this.comisionService = comisionService;
        this.conversionService = conversionService;
    }

    public DesgloseCotizacion calcular(BigDecimal monto, Moneda origen, Moneda destino, TipoCambio oficial,
                                       PoliticaPrecios politica) {
        TasaOfrecida ofrecida = margenService.aplicar(oficial, politica);
        TipoCambio tasasOfrecidas = new TipoCambio(oficial.fechaReferencia(), ofrecida.compra(), ofrecida.venta(),
                oficial.fuente());

        BigDecimal comision = comisionService.calcular(origen, monto, politica);
        BigDecimal neto = monto.subtract(comision);
        ResultadoConversion oferta = conversionService.convertir(neto, origen, destino, tasasOfrecidas);
        ResultadoConversion referencial = conversionService.convertir(monto, origen, destino, oficial);

        boolean vendeUsd = origen == Moneda.USD;
        return new DesgloseCotizacion(origen, destino, monto, referencial.tipoCambioAplicado(),
                oferta.tipoCambioAplicado(), vendeUsd ? ofrecida.margenCompraPct() : ofrecida.margenVentaPct(),
                comision, neto, oferta.resultado(), referencial.resultado());
    }
}
