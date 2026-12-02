package pe.edu.utp.divisas.ordenes;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.divisas.bancos.CuentaBancariaService;
import pe.edu.utp.divisas.bancos.FlujoCuenta;
import pe.edu.utp.divisas.cotizaciones.CicloVidaCotizacionService;
import pe.edu.utp.divisas.cotizaciones.Cotizacion;
import pe.edu.utp.divisas.cotizaciones.CondicionesCotizacion;
import pe.edu.utp.divisas.cotizaciones.ConsultaCotizacionesService;
import pe.edu.utp.divisas.transversales.AuditoriaService;
import pe.edu.utp.divisas.usuarios.EstadoCuenta;
import pe.edu.utp.divisas.usuarios.UsuarioService;

// Crea la orden a partir de una cotizacion aceptada: valida cuentas, consume la cotizacion (una sola vez) y copia
// sus condiciones tal como se aceptaron. Todo en una transaccion: si algo falla, la cotizacion no queda gastada.
@Service
public class CrearOrdenService {

    private final UsuarioService usuarios;
    private final ConsultaCotizacionesService cotizaciones;
    private final CicloVidaCotizacionService cicloVidaCotizacion;
    private final CuentaBancariaService cuentas;
    private final OrdenCambioRepository repositorio;
    private final ConsultaOrdenesService consulta;
    private final OrdenesProperties propiedades;
    private final AuditoriaService auditoria;
    private final Clock reloj;

    public CrearOrdenService(UsuarioService usuarios, ConsultaCotizacionesService cotizaciones,
                             CicloVidaCotizacionService cicloVidaCotizacion, CuentaBancariaService cuentas,
                             OrdenCambioRepository repositorio, ConsultaOrdenesService consulta,
                             OrdenesProperties propiedades, AuditoriaService auditoria, Clock reloj) {
        this.usuarios = usuarios;
        this.cotizaciones = cotizaciones;
        this.cicloVidaCotizacion = cicloVidaCotizacion;
        this.cuentas = cuentas;
        this.repositorio = repositorio;
        this.consulta = consulta;
        this.propiedades = propiedades;
        this.auditoria = auditoria;
        this.reloj = reloj;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public OrdenResponse crear(Long usuarioId, CrearOrdenRequest request) {
        if (usuarios.obtenerUsuario(usuarioId).estado() != EstadoCuenta.ACTIVA) {
            throw new CuentaNoVerificadaException();
        }
        Cotizacion cotizacion = cotizaciones.obtenerPropia(request.cotizacionId(), usuarioId);
        cuentas.obtenerPropia(usuarioId, request.cuentaOrigenId(), FlujoCuenta.ENVIO, cotizacion.getMonedaOrigen());
        cuentas.obtenerPropia(usuarioId, request.cuentaDestinoId(), FlujoCuenta.RECEPCION,
                cotizacion.getMonedaDestino());

        CondicionesCotizacion condiciones = cicloVidaCotizacion.consumir(request.cotizacionId(), usuarioId);
        LocalDateTime ahora = LocalDateTime.now(reloj);
        try {
            OrdenCambio orden = repositorio.saveAndFlush(new OrdenCambio(UUID.randomUUID().toString(), condiciones,
                    request.cuentaOrigenId(), request.cuentaDestinoId(), ahora,
                    ahora.plusMinutes(propiedades.plazoPagoMinutos())));
            auditoria.registrarEvento("ORDEN_CREADA", usuarioId, "ordenId=" + orden.getId() + " cotizacionId="
                    + orden.getCotizacionId() + " " + orden.getImporteOrigen() + " " + orden.getMonedaOrigen()
                    + " -> " + orden.getImporteFinal() + " " + orden.getMonedaDestino());
            return consulta.respuesta(orden);
        } catch (DataIntegrityViolationException e) {
            throw new OrdenDuplicadaException();
        }
    }
}
