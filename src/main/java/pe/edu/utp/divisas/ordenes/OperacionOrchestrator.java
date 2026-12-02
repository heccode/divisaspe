package pe.edu.utp.divisas.ordenes;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Service;
import pe.edu.utp.divisas.divisas.ConversionPort;
import pe.edu.utp.divisas.divisas.InvalidConversionException;
import pe.edu.utp.divisas.divisas.ResultadoConversion;
import pe.edu.utp.divisas.divisas.ValidacionService;
import pe.edu.utp.divisas.integration.sunat.ConsultaRucAdapter;
import pe.edu.utp.divisas.mercado.TipoCambio;
import pe.edu.utp.divisas.mercado.TipoCambioProvider;
import pe.edu.utp.divisas.transversales.AuditoriaService;
import pe.edu.utp.divisas.transversales.ValidadorRuc;
import pe.edu.utp.divisas.usuarios.UsuarioService;

@Service
public class OperacionOrchestrator {

    private final TipoCambioProvider tipoCambioProvider;
    private final ConversionPort conversionService;
    private final ValidacionService validacionService;
    private final ValidadorRuc validadorRuc;
    private final UsuarioService usuarioService;
    private final HistorialService historialService;
    private final AuditoriaService auditoriaService;
    private final ConsultaRucAdapter consultaRucAdapter;

    public OperacionOrchestrator(TipoCambioProvider tipoCambioProvider, ConversionPort conversionService,
                                 ValidacionService validacionService, ValidadorRuc validadorRuc,
                                 UsuarioService usuarioService, HistorialService historialService,
                                 AuditoriaService auditoriaService, ConsultaRucAdapter consultaRucAdapter) {
        this.consultaRucAdapter = consultaRucAdapter;
        this.usuarioService = usuarioService;
        this.historialService = historialService;
        this.auditoriaService = auditoriaService;
        this.tipoCambioProvider = tipoCambioProvider;
        this.conversionService = conversionService;
        this.validacionService = validacionService;
        this.validadorRuc = validadorRuc;
    }

    public TipoCambio consultarTipoCambio() {
        return tipoCambioProvider.obtenerTipoCambio();
    }

    public ConversionResponse convertirReferencial(ConversionRequest request) {
        validacionService.validarMonto(request.monto());
        validacionService.validarParMonedas(request.monedaOrigen(), request.monedaDestino());
        Long usuarioId = request.usuarioId();
        if (usuarioId != null) {
            usuarioService.obtenerUsuario(usuarioId);
        }
        BigDecimal monto = usuarioId == null ? request.monto() : request.monto().setScale(2, RoundingMode.HALF_UP);
        if (usuarioId != null) {
            validarImporteGuardado(monto);
        }
        TipoCambio tipoCambio = tipoCambioProvider.obtenerTipoCambio();
        ResultadoConversion resultado = conversionService.convertir(
                monto, request.monedaOrigen(), request.monedaDestino(), tipoCambio);
        ConversionResponse respuesta = new ConversionResponse(
                monto,
                request.monedaOrigen(),
                request.monedaDestino(),
                resultado.tipoCambioAplicado(),
                resultado.resultado(),
                tipoCambio.fechaReferencia(),
                tipoCambio.fuente(),
                ConversionResponse.MENSAJE_REFERENCIAL);

        if (usuarioId == null) {
            auditoriaService.registrarEvento("CONVERSION_NO_REGISTRADA", null, resumen(respuesta));
            return respuesta;
        }
        validarImporteGuardado(respuesta.resultado());
        OperacionResponse operacion = historialService.registrarOperacion(usuarioId, respuesta);
        auditoriaService.registrarEvento("CONVERSION_REGISTRADA", usuarioId,
                "operacionId=" + operacion.id() + " " + resumen(respuesta));
        return respuesta.conOperacionId(operacion.id());
    }

    public void consultarRuc(String ruc) {
        validadorRuc.validarRuc(ruc);
        consultaRucAdapter.consultarRuc(ruc);
    }

    public List<OperacionResponse> consultarHistorial(Long usuarioId) {
        List<OperacionResponse> historial = historialService.consultarHistorial(usuarioId);
        auditoriaService.registrarEvento("HISTORIAL_CONSULTADO", usuarioId, "operaciones=" + historial.size());
        return historial;
    }

    private static void validarImporteGuardado(BigDecimal importe) {
        if (importe.signum() <= 0 || importe.precision() - importe.scale() > 17) {
            throw new InvalidConversionException("El importe debe poder guardarse con dos decimales y ser mayor que cero.");
        }
    }

    private static String resumen(ConversionResponse r) {
        return r.montoOriginal() + " " + r.monedaOrigen() + " -> " + r.resultado() + " " + r.monedaDestino();
    }
}
