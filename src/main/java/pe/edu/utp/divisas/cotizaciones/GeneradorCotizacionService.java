package pe.edu.utp.divisas.cotizaciones;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.stereotype.Service;
import pe.edu.utp.divisas.divisas.ValidacionService;
import pe.edu.utp.divisas.precios.LimitesOperativosService;
import pe.edu.utp.divisas.precios.PoliticaPrecios;
import pe.edu.utp.divisas.precios.PoliticaPreciosService;
import pe.edu.utp.divisas.transversales.AuditoriaService;

// Emite y guarda una cotizacion: valida, aplica la politica vigente, calcula y fija la vigencia.
@Service
public class GeneradorCotizacionService {

    private final ValidacionService validacionService;
    private final PoliticaPreciosService politicaService;
    private final LimitesOperativosService limites;
    private final ReferenciaCambiariaService referenciaService;
    private final CalculoCotizacionService calculo;
    private final VigenciaCotizacionService vigencia;
    private final CotizacionRepository repositorio;
    private final AuditoriaService auditoria;
    private final Clock reloj;

    public GeneradorCotizacionService(ValidacionService validacionService, PoliticaPreciosService politicaService,
                                      LimitesOperativosService limites, ReferenciaCambiariaService referenciaService,
                                      CalculoCotizacionService calculo, VigenciaCotizacionService vigencia,
                                      CotizacionRepository repositorio, AuditoriaService auditoria, Clock reloj) {
        this.validacionService = validacionService;
        this.politicaService = politicaService;
        this.limites = limites;
        this.referenciaService = referenciaService;
        this.calculo = calculo;
        this.vigencia = vigencia;
        this.repositorio = repositorio;
        this.auditoria = auditoria;
        this.reloj = reloj;
    }

    public CotizacionDetalleResponse generar(Long usuarioId, CotizacionRequest request) {
        validacionService.validarMonto(request.monto());
        validacionService.validarParMonedas(request.monedaOrigen(), request.monedaDestino());
        // El importe se guarda con 2 decimales; el calculo parte del mismo valor que queda registrado.
        BigDecimal monto = request.monto().setScale(2, RoundingMode.HALF_UP);
        validacionService.validarMonto(monto);
        PoliticaPrecios politica = politicaService.vigente();
        limites.validar(request.monedaOrigen(), monto, politica);

        ReferenciaCambiaria referencia = referenciaService.obtener();
        if (referencia.desactualizada()) {
            throw new TasaDesactualizadaException(referencia.aviso());
        }
        DesgloseCotizacion desglose = calculo.calcular(monto, request.monedaOrigen(), request.monedaDestino(),
                referencia.oficial(), politica);

        LocalDateTime emision = LocalDateTime.now(reloj);
        Cotizacion cotizacion = repositorio.save(new Cotizacion(UUID.randomUUID().toString(), usuarioId, desglose,
                referencia, emision, vigencia.vencimiento(emision)));
        auditoria.registrarEvento("COTIZACION_EMITIDA", usuarioId, "cotizacionId=" + cotizacion.getId() + " "
                + monto + " " + desglose.monedaOrigen() + " -> " + desglose.importeFinal() + " "
                + desglose.monedaDestino());
        return CotizacionDetalleResponse.desde(cotizacion, emision);
    }
}
