package pe.edu.utp.divisas.usuarios;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PreferenciaService {

    private final PreferenciaUsuarioRepository preferencias;
    private final UsuarioService usuarios;

    public PreferenciaService(PreferenciaUsuarioRepository preferencias, UsuarioService usuarios) {
        this.preferencias = preferencias;
        this.usuarios = usuarios;
    }

    @Transactional(readOnly = true)
    public PreferenciasResponse obtener(Long usuarioId) {
        usuarios.verificarExiste(usuarioId);
        return aRespuesta(preferencias.findById(usuarioId).orElseGet(() -> new PreferenciaUsuario(usuarioId)));
    }

    @Transactional
    public PreferenciasResponse actualizar(Long usuarioId, PreferenciasRequest request) {
        usuarios.verificarExiste(usuarioId);
        if (request.monedaOrigen() == request.monedaDestino()) {
            throw new DatosUsuarioInvalidosException("La moneda de origen y la de destino deben ser distintas.");
        }
        PreferenciaUsuario p = preferencias.findById(usuarioId).orElseGet(() -> new PreferenciaUsuario(usuarioId));
        p.actualizar(request.monedaOrigen(), request.monedaDestino(), request.notificarOperaciones(),
                request.notificarTipoCambio());
        return aRespuesta(preferencias.save(p));
    }

    private static PreferenciasResponse aRespuesta(PreferenciaUsuario p) {
        return new PreferenciasResponse(p.getMonedaOrigen(), p.getMonedaDestino(), p.isNotificarOperaciones(),
                p.isNotificarTipoCambio());
    }
}
