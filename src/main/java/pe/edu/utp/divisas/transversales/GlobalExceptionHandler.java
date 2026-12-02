package pe.edu.utp.divisas.transversales;

import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.transaction.TransactionException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import pe.edu.utp.divisas.bancos.CuentaBancariaDuplicadaException;
import pe.edu.utp.divisas.bancos.CuentaBancariaInvalidaException;
import pe.edu.utp.divisas.cotizaciones.CotizacionNoEncontradaException;
import pe.edu.utp.divisas.cotizaciones.CotizacionNoUtilizableException;
import pe.edu.utp.divisas.cotizaciones.TasaDesactualizadaException;
import pe.edu.utp.divisas.divisas.InvalidConversionException;
import pe.edu.utp.divisas.integration.bcrp.BcrpUnavailableException;
import pe.edu.utp.divisas.integration.conversion.ServicioConversionNoDisponibleException;
import pe.edu.utp.divisas.integration.sunat.SunatNoIntegradoException;
import pe.edu.utp.divisas.mercado.FuenteDesconocidaException;
import pe.edu.utp.divisas.mercado.NoProcessableExchangeRateException;
import pe.edu.utp.divisas.mercado.ProveedorNoDisponibleException;
import pe.edu.utp.divisas.mercado.RangoFechasInvalidoException;
import pe.edu.utp.divisas.mercado.TasaNoEncontradaException;
import pe.edu.utp.divisas.comprobantes.ComprobanteNoEncontradoException;
import pe.edu.utp.divisas.liquidacion.DesembolsoDuplicadoException;
import pe.edu.utp.divisas.ordenes.CuentaNoVerificadaException;
import pe.edu.utp.divisas.ordenes.InstruccionesNoGeneradasException;
import pe.edu.utp.divisas.pagos.PagoDuplicadoException;
import pe.edu.utp.divisas.ordenes.OrdenDuplicadaException;
import pe.edu.utp.divisas.ordenes.OrdenEstadoInvalidoException;
import pe.edu.utp.divisas.ordenes.OrdenNoEncontradaException;
import pe.edu.utp.divisas.precios.LimiteOperacionException;
import pe.edu.utp.divisas.precios.PoliticaPreciosInvalidaException;
import pe.edu.utp.divisas.seguridad.AccesoDenegadoException;
import pe.edu.utp.divisas.seguridad.CredencialesInvalidasException;
import pe.edu.utp.divisas.seguridad.CuentaNoDisponibleException;
import pe.edu.utp.divisas.seguridad.DemasiadosIntentosException;
import pe.edu.utp.divisas.seguridad.NoAutenticadoException;
import pe.edu.utp.divisas.seguridad.PasswordActualIncorrectaException;
import pe.edu.utp.divisas.seguridad.SolicitudFrecuenteException;
import pe.edu.utp.divisas.seguridad.TokenInvalidoException;
import pe.edu.utp.divisas.usuarios.EstadoCuenta;
import pe.edu.utp.divisas.usuarios.DatosUsuarioInvalidosException;
import pe.edu.utp.divisas.usuarios.EmailDuplicadoException;
import pe.edu.utp.divisas.usuarios.UsuarioNoEncontradoException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> validacion(MethodArgumentNotValidException e) {
        String detalle = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getDefaultMessage())
                .sorted()
                .collect(Collectors.joining("; "));
        return error(HttpStatus.BAD_REQUEST, "REQUEST_INVALIDO", detalle);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> cuerpoIlegible(HttpMessageNotReadableException e) {
        return error(HttpStatus.BAD_REQUEST, "REQUEST_INVALIDO",
                "Cuerpo de la solicitud invalido. Revisa los campos y sus valores permitidos (monedas: USD, PEN).");
    }

    @ExceptionHandler(InvalidConversionException.class)
    public ResponseEntity<ApiError> conversionInvalida(InvalidConversionException e) {
        return error(HttpStatus.BAD_REQUEST, "CONVERSION_INVALIDA", e.getMessage());
    }

    @ExceptionHandler(UsuarioNoEncontradoException.class)
    public ResponseEntity<ApiError> usuarioNoEncontrado(UsuarioNoEncontradoException e) {
        return error(HttpStatus.NOT_FOUND, "USUARIO_NO_ENCONTRADO", e.getMessage());
    }

    @ExceptionHandler(EmailDuplicadoException.class)
    public ResponseEntity<ApiError> emailDuplicado(EmailDuplicadoException e) {
        return error(HttpStatus.CONFLICT, "EMAIL_DUPLICADO", e.getMessage());
    }

    @ExceptionHandler(CuentaBancariaInvalidaException.class)
    public ResponseEntity<ApiError> cuentaInvalida(CuentaBancariaInvalidaException e) {
        return error(HttpStatus.BAD_REQUEST, "CUENTA_BANCARIA_INVALIDA", e.getMessage());
    }

    @ExceptionHandler(CuentaBancariaDuplicadaException.class)
    public ResponseEntity<ApiError> cuentaDuplicada(CuentaBancariaDuplicadaException e) {
        return error(HttpStatus.CONFLICT, "CUENTA_BANCARIA_DUPLICADA", e.getMessage());
    }

    @ExceptionHandler(DatosUsuarioInvalidosException.class)
    public ResponseEntity<ApiError> datosUsuarioInvalidos(DatosUsuarioInvalidosException e) {
        return error(HttpStatus.BAD_REQUEST, "DATOS_USUARIO_INVALIDOS", e.getMessage());
    }

    @ExceptionHandler(PasswordActualIncorrectaException.class)
    public ResponseEntity<ApiError> passwordActualIncorrecta(PasswordActualIncorrectaException e) {
        return error(HttpStatus.BAD_REQUEST, "PASSWORD_ACTUAL_INCORRECTA", e.getMessage());
    }

    @ExceptionHandler(CredencialesInvalidasException.class)
    public ResponseEntity<ApiError> credencialesInvalidas(CredencialesInvalidasException e) {
        return error(HttpStatus.UNAUTHORIZED, "CREDENCIALES_INVALIDAS", e.getMessage());
    }

    @ExceptionHandler(TokenInvalidoException.class)
    public ResponseEntity<ApiError> tokenInvalido(TokenInvalidoException e) {
        return error(HttpStatus.BAD_REQUEST, "TOKEN_INVALIDO", e.getMessage());
    }

    @ExceptionHandler(DemasiadosIntentosException.class)
    public ResponseEntity<ApiError> demasiadosIntentos(DemasiadosIntentosException e) {
        return error(HttpStatus.TOO_MANY_REQUESTS, "DEMASIADOS_INTENTOS", e.getMessage());
    }

    @ExceptionHandler(SolicitudFrecuenteException.class)
    public ResponseEntity<ApiError> solicitudFrecuente(SolicitudFrecuenteException e) {
        return error(HttpStatus.TOO_MANY_REQUESTS, "SOLICITUD_FRECUENTE", e.getMessage());
    }

    @ExceptionHandler(CuentaNoDisponibleException.class)
    public ResponseEntity<ApiError> cuentaNoDisponible(CuentaNoDisponibleException e) {
        return error(HttpStatus.FORBIDDEN,
                e.getEstado() == EstadoCuenta.BLOQUEADA ? "CUENTA_BLOQUEADA" : "CUENTA_INACTIVA", e.getMessage());
    }

    @ExceptionHandler(NoAutenticadoException.class)
    public ResponseEntity<ApiError> noAutenticado(NoAutenticadoException e) {
        return error(HttpStatus.UNAUTHORIZED, "NO_AUTENTICADO", e.getMessage());
    }

    @ExceptionHandler(AccesoDenegadoException.class)
    public ResponseEntity<ApiError> accesoDenegado(AccesoDenegadoException e) {
        return error(HttpStatus.FORBIDDEN, "ACCESO_DENEGADO", e.getMessage());
    }

    @ExceptionHandler(SunatNoIntegradoException.class)
    public ResponseEntity<ApiError> sunatNoIntegrado(SunatNoIntegradoException e) {
        return error(HttpStatus.NOT_IMPLEMENTED, "SUNAT_NO_INTEGRADO", e.getMessage());
    }

    @ExceptionHandler(ServicioConversionNoDisponibleException.class)
    public ResponseEntity<ApiError> conversionNoDisponible(ServicioConversionNoDisponibleException e) {
        log.warn("Servicio de conversion no disponible: {}", e.getMessage());
        return error(HttpStatus.BAD_GATEWAY, "CONVERSION_NO_DISPONIBLE", "No fue posible contactar el servicio de conversion.");
    }

    @ExceptionHandler(BcrpUnavailableException.class)
    public ResponseEntity<ApiError> bcrpNoDisponible(BcrpUnavailableException e) {
        log.warn("BCRPData no disponible: {}", e.getMessage());
        return error(HttpStatus.BAD_GATEWAY, "BCRP_NO_DISPONIBLE", "No fue posible consultar BCRPData.");
    }

    @ExceptionHandler(ProveedorNoDisponibleException.class)
    public ResponseEntity<ApiError> proveedorNoDisponible(ProveedorNoDisponibleException e) {
        log.warn("Proveedor de tasas no disponible: {}", e.getMessage());
        return error(HttpStatus.BAD_GATEWAY, "PROVEEDOR_NO_DISPONIBLE",
                "No fue posible consultar el proveedor de tasas.");
    }

    @ExceptionHandler(RangoFechasInvalidoException.class)
    public ResponseEntity<ApiError> rangoInvalido(RangoFechasInvalidoException e) {
        return error(HttpStatus.BAD_REQUEST, "RANGO_FECHAS_INVALIDO", e.getMessage());
    }

    @ExceptionHandler(FuenteDesconocidaException.class)
    public ResponseEntity<ApiError> fuenteDesconocida(FuenteDesconocidaException e) {
        return error(HttpStatus.BAD_REQUEST, "FUENTE_DESCONOCIDA", e.getMessage());
    }

    @ExceptionHandler(TasaNoEncontradaException.class)
    public ResponseEntity<ApiError> tasaNoEncontrada(TasaNoEncontradaException e) {
        return error(HttpStatus.NOT_FOUND, "TASA_NO_ENCONTRADA", e.getMessage());
    }

    @ExceptionHandler(LimiteOperacionException.class)
    public ResponseEntity<ApiError> limiteOperacion(LimiteOperacionException e) {
        return error(HttpStatus.UNPROCESSABLE_ENTITY, "MONTO_FUERA_DE_LIMITES", e.getMessage());
    }

    @ExceptionHandler(CotizacionNoEncontradaException.class)
    public ResponseEntity<ApiError> cotizacionNoEncontrada(CotizacionNoEncontradaException e) {
        return error(HttpStatus.NOT_FOUND, "COTIZACION_NO_ENCONTRADA", e.getMessage());
    }

    @ExceptionHandler(CotizacionNoUtilizableException.class)
    public ResponseEntity<ApiError> cotizacionNoUtilizable(CotizacionNoUtilizableException e) {
        return error(HttpStatus.CONFLICT, e.codigo(), e.getMessage());
    }

    @ExceptionHandler(OrdenNoEncontradaException.class)
    public ResponseEntity<ApiError> ordenNoEncontrada(OrdenNoEncontradaException e) {
        return error(HttpStatus.NOT_FOUND, "ORDEN_NO_ENCONTRADA", e.getMessage());
    }

    @ExceptionHandler(OrdenEstadoInvalidoException.class)
    public ResponseEntity<ApiError> ordenEstadoInvalido(OrdenEstadoInvalidoException e) {
        return error(HttpStatus.CONFLICT, e.codigo(), e.getMessage());
    }

    @ExceptionHandler(OrdenDuplicadaException.class)
    public ResponseEntity<ApiError> ordenDuplicada(OrdenDuplicadaException e) {
        return error(HttpStatus.CONFLICT, "ORDEN_DUPLICADA", e.getMessage());
    }

    @ExceptionHandler(PagoDuplicadoException.class)
    public ResponseEntity<ApiError> pagoDuplicado(PagoDuplicadoException e) {
        return error(HttpStatus.CONFLICT, "PAGO_DUPLICADO", e.getMessage());
    }

    @ExceptionHandler(DesembolsoDuplicadoException.class)
    public ResponseEntity<ApiError> desembolsoDuplicado(DesembolsoDuplicadoException e) {
        return error(HttpStatus.CONFLICT, "DESEMBOLSO_DUPLICADO", e.getMessage());
    }

    @ExceptionHandler(InstruccionesNoGeneradasException.class)
    public ResponseEntity<ApiError> instruccionesNoGeneradas(InstruccionesNoGeneradasException e) {
        return error(HttpStatus.CONFLICT, "INSTRUCCIONES_NO_GENERADAS", e.getMessage());
    }

    @ExceptionHandler(ComprobanteNoEncontradoException.class)
    public ResponseEntity<ApiError> comprobanteNoEncontrado(ComprobanteNoEncontradoException e) {
        return error(HttpStatus.NOT_FOUND, "COMPROBANTE_NO_ENCONTRADO", e.getMessage());
    }

    @ExceptionHandler(CuentaNoVerificadaException.class)
    public ResponseEntity<ApiError> cuentaNoVerificada(CuentaNoVerificadaException e) {
        return error(HttpStatus.FORBIDDEN, "CUENTA_NO_VERIFICADA", e.getMessage());
    }

    @ExceptionHandler(TasaDesactualizadaException.class)
    public ResponseEntity<ApiError> tasaDesactualizada(TasaDesactualizadaException e) {
        return error(HttpStatus.UNPROCESSABLE_ENTITY, "TASA_DESACTUALIZADA", e.getMessage());
    }

    @ExceptionHandler(PoliticaPreciosInvalidaException.class)
    public ResponseEntity<ApiError> politicaInvalida(PoliticaPreciosInvalidaException e) {
        return error(HttpStatus.BAD_REQUEST, "POLITICA_PRECIOS_INVALIDA", e.getMessage());
    }

    @ExceptionHandler(NoProcessableExchangeRateException.class)
    public ResponseEntity<ApiError> sinDatos(NoProcessableExchangeRateException e) {
        log.warn("Sin tipo de cambio procesable: {}", e.getMessage());
        return error(HttpStatus.UNPROCESSABLE_ENTITY, "TIPO_CAMBIO_NO_PROCESABLE", e.getMessage());
    }

    @ExceptionHandler({DataAccessException.class, TransactionException.class})
    public ResponseEntity<ApiError> baseDatos(Exception e) {
        log.error("Base de datos no disponible o con error", e);
        return error(HttpStatus.SERVICE_UNAVAILABLE, "BASE_DATOS_NO_DISPONIBLE",
                "No fue posible acceder a la base de datos.");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> parametroInvalido(MethodArgumentTypeMismatchException e) {
        return error(HttpStatus.BAD_REQUEST, "REQUEST_INVALIDO", "El parametro '" + e.getName() + "' no es valido.");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiError> rutaInexistente(NoResourceFoundException e) {
        return error(HttpStatus.NOT_FOUND, "RUTA_NO_ENCONTRADA", "El recurso solicitado no existe.");
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiError> metodoNoPermitido(HttpRequestMethodNotSupportedException e) {
        return error(HttpStatus.METHOD_NOT_ALLOWED, "METODO_NO_PERMITIDO", "Metodo HTTP no permitido para este recurso.");
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiError> tipoNoSoportado(HttpMediaTypeNotSupportedException e) {
        return error(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "TIPO_NO_SOPORTADO", "El Content-Type debe ser application/json.");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> inesperado(Exception e) {
        log.error("Error interno no previsto", e);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "ERROR_INTERNO", "Error interno no previsto.");
    }

    private static ResponseEntity<ApiError> error(HttpStatus status, String codigo, String mensaje) {
        return ResponseEntity.status(status).body(new ApiError(codigo, mensaje));
    }
}
