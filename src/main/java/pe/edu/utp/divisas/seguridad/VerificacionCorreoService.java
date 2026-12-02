package pe.edu.utp.divisas.seguridad;

import java.time.Duration;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.divisas.transversales.CanalCorreo;
import pe.edu.utp.divisas.usuarios.DatosUsuarioInvalidosException;
import pe.edu.utp.divisas.usuarios.Usuario;
import pe.edu.utp.divisas.usuarios.UsuarioNoEncontradoException;
import pe.edu.utp.divisas.usuarios.UsuarioRepository;

@Service
public class VerificacionCorreoService {

    private static final Duration ENFRIAMIENTO = Duration.ofSeconds(60);

    private final TokenSeguridadService tokens;
    private final UsuarioRepository usuarios;
    private final CanalCorreo correo;
    private final EventoSeguridadService eventos;
    private final Duration vigencia;
    private final String urlFrontend;

    public VerificacionCorreoService(TokenSeguridadService tokens, UsuarioRepository usuarios, CanalCorreo correo,
                                     EventoSeguridadService eventos,
                                     @Value("${seguridad.tokens.verificacion-horas}") long vigenciaHoras,
                                     @Value("${seguridad.correo.url-frontend}") String urlFrontend) {
        this.tokens = tokens;
        this.usuarios = usuarios;
        this.correo = correo;
        this.eventos = eventos;
        this.vigencia = Duration.ofHours(vigenciaHoras);
        this.urlFrontend = urlFrontend.replaceAll("/+$", "");
    }

    public void enviar(Long usuarioId, String email, String nombre) {
        String token = tokens.emitir(usuarioId, TipoToken.VERIFICACION_CORREO, vigencia);
        String enlace = urlFrontend + "/verificar-correo?token=" + token;
        correo.enviarVerificacion(usuarioId, email, "Verifica tu correo en DivisaPE",
                "Hola " + nombre + ",\n\nConfirma tu correo para activar tu cuenta con este enlace (vale "
                        + vigencia.toHours() + " horas y solo se puede usar una vez):\n"
                        + enlace + "\n\nSi no creaste una cuenta en DivisaPE, ignora este mensaje.", token, enlace);
        eventos.registrar("VERIFICACION_ENVIADA", usuarioId, "enlace de verificacion enviado");
    }

    public void cambioDeCorreo(Long usuarioId, String email, String nombre) {
        tokens.invalidarPendientes(usuarioId, TipoToken.RECUPERACION_ACCESO);
        enviar(usuarioId, email, nombre);
    }

    @Transactional
    public void reenviar(Long usuarioId) {
        Usuario usuario = usuarios.bloquearPorId(usuarioId).orElseThrow(() -> new UsuarioNoEncontradoException(usuarioId));
        if (usuario.isCorreoVerificado()) {
            throw new DatosUsuarioInvalidosException("Tu correo ya está verificado.");
        }
        long espera = tokens.segundosDeEspera(usuarioId, TipoToken.VERIFICACION_CORREO, ENFRIAMIENTO);
        if (espera > 0) {
            throw new SolicitudFrecuenteException(espera);
        }
        enviar(usuarioId, usuario.getEmail(), usuario.getNombre());
    }

    // Ultimo enlace de verificacion que retuvo el correo simulado para el usuario. Vacio si el correo ya esta verificado
    // o si el canal no guarda mensajes (modo sin proveedor): los enlaces de recuperacion nunca se exponen.
    @Transactional(readOnly = true)
    public Optional<CorreoSimuladoResponse> mensajeSimulado(Long usuarioId) {
        Usuario usuario = usuarios.findById(usuarioId).orElseThrow(() -> new UsuarioNoEncontradoException(usuarioId));
        if (usuario.isCorreoVerificado()) {
            return Optional.empty();
        }
        return correo.verificacionSimulada(usuarioId)
                .filter(m -> tokens.vigentePara(m.token(), usuarioId, TipoToken.VERIFICACION_CORREO))
                .map(m -> new CorreoSimuladoResponse(m.asunto(), m.enlace(), m.fecha(), CorreoSimuladoResponse.AVISO));
    }

    @Transactional
    public void confirmar(String token) {
        Long usuarioId = tokens.consumir(token, TipoToken.VERIFICACION_CORREO);
        Usuario usuario = usuarios.findById(usuarioId).orElseThrow(TokenInvalidoException::new);
        usuario.verificarCorreo();
        usuarios.save(usuario);
        eventos.registrar("CORREO_VERIFICADO", usuarioId, "correo confirmado");
    }
}
