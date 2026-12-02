package pe.edu.utp.divisas.bancos;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.divisas.divisas.Moneda;
import pe.edu.utp.divisas.seguridad.AccesoDenegadoException;
import pe.edu.utp.divisas.transversales.AuditoriaService;
import pe.edu.utp.divisas.usuarios.UsuarioService;

@Service
public class CuentaBancariaService {

    private final CuentaBancariaRepository cuentas;
    private final BancoRepository bancos;
    private final UsuarioService usuarios;
    private final AuditoriaService auditoria;

    public CuentaBancariaService(CuentaBancariaRepository cuentas, BancoRepository bancos,
                                 UsuarioService usuarios, AuditoriaService auditoria) {
        this.cuentas = cuentas;
        this.bancos = bancos;
        this.usuarios = usuarios;
        this.auditoria = auditoria;
    }

    @Transactional(readOnly = true)
    public List<CuentaBancariaResponse> listar(Long usuarioId) {
        usuarios.verificarExiste(usuarioId);
        return cuentas.findByUsuarioIdOrderByFechaRegistroDescIdDesc(usuarioId).stream()
                .map(CuentaBancariaService::aRespuesta)
                .toList();
    }

    @Transactional
    public CuentaBancariaResponse registrar(Long usuarioId, CuentaBancariaRequest request) {
        usuarios.verificarExiste(usuarioId);
        Banco banco = bancos.findById(request.bancoId())
                .orElseThrow(() -> new CuentaBancariaInvalidaException("El banco seleccionado no esta disponible."));
        // Los tres primeros digitos del CCI identifican a la entidad emisora.
        if (!request.cci().startsWith(banco.getPrefijoCci())) {
            throw new CuentaBancariaInvalidaException("El CCI no corresponde al banco " + banco.getNombre() + ".");
        }
        if (cuentas.existsByUsuarioIdAndFlujoAndCci(usuarioId, request.flujo(), request.cci())) {
            throw new CuentaBancariaDuplicadaException();
        }
        String titular = request.titular().trim().replaceAll("\\s+", " ");
        try {
            CuentaBancaria cuenta = cuentas.saveAndFlush(new CuentaBancaria(usuarioId, request.flujo(),
                    request.moneda(), banco, request.numeroCuenta(), request.cci(), titular));
            auditoria.registrarEvento("CUENTA_BANCARIA_REGISTRADA", usuarioId,
                    request.flujo() + " " + request.moneda() + " " + banco.getCodigo());
            return aRespuesta(cuenta);
        } catch (DataIntegrityViolationException e) {
            throw new CuentaBancariaDuplicadaException();
        }
    }

    // Cuenta propia del usuario, del flujo y la moneda que exige una operacion; si es de otro usuario, se niega el acceso.
    @Transactional(readOnly = true)
    public CuentaBancariaResponse obtenerPropia(Long usuarioId, Long cuentaId, FlujoCuenta flujo, Moneda moneda) {
        CuentaBancaria cuenta = cuentas.findById(cuentaId)
                .orElseThrow(() -> new CuentaBancariaInvalidaException("La cuenta bancaria seleccionada no existe."));
        if (!cuenta.getUsuarioId().equals(usuarioId)) {
            throw new AccesoDenegadoException();
        }
        if (cuenta.getFlujo() != flujo || cuenta.getMoneda() != moneda) {
            String uso = flujo == FlujoCuenta.ENVIO ? "de envío" : "de recepción";
            throw new CuentaBancariaInvalidaException("Elige una cuenta " + uso + " en " + moneda + ".");
        }
        return aRespuesta(cuenta);
    }

    @Transactional(readOnly = true)
    public Map<Long, CuentaBancariaResponse> porIds(Collection<Long> ids) {
        return cuentas.findAllById(ids).stream()
                .collect(Collectors.toMap(CuentaBancaria::getId, CuentaBancariaService::aRespuesta));
    }

    private static CuentaBancariaResponse aRespuesta(CuentaBancaria c) {
        return new CuentaBancariaResponse(c.getId(), c.getFlujo(), c.getMoneda(), BancoService.aRespuesta(c.getBanco()),
                c.getNumeroCuenta(), c.getCci(), c.getTitular(), c.getFechaRegistro());
    }
}
