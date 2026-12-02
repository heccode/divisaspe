package pe.edu.utp.divisas.seguridad;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.divisas.usuarios.UsuarioRepository;

@Service
public class TokenSeguridadService {

    private static final int BYTES_TOKEN = 32;

    private final TokenSeguridadRepository tokens;
    private final UsuarioRepository usuarios;
    private final SecureRandom azar = new SecureRandom();

    public TokenSeguridadService(TokenSeguridadRepository tokens, UsuarioRepository usuarios) {
        this.tokens = tokens;
        this.usuarios = usuarios;
    }

    // Solo se guarda el hash: el valor en claro existe unicamente en el mensaje enviado al usuario.
    @Transactional
    public String emitir(Long usuarioId, TipoToken tipo, Duration vigencia) {
        LocalDateTime ahora = LocalDateTime.now();
        tokens.invalidarPendientes(usuarioId, tipo, ahora);
        byte[] bytes = new byte[BYTES_TOKEN];
        azar.nextBytes(bytes);
        String valor = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        tokens.save(new TokenSeguridad(usuarioId, tipo, hash(valor), ahora, ahora.plus(vigencia)));
        return valor;
    }

    // El UPDATE condicional hace que dos usos simultaneos del mismo token no puedan ganar ambos.
    @Transactional
    public Long consumir(String valor, TipoToken tipo) {
        if (valor == null || valor.isBlank() || valor.length() > 128) {
            throw new TokenInvalidoException();
        }
        String hash = hash(valor.trim());
        Long usuarioId = tokens.findByHashToken(hash).orElseThrow(TokenInvalidoException::new).getUsuarioId();
        usuarios.bloquearPorId(usuarioId).orElseThrow(TokenInvalidoException::new);
        if (tokens.consumir(hash, tipo, LocalDateTime.now()) == 0) {
            throw new TokenInvalidoException();
        }
        return usuarioId;
    }

    @Transactional
    public void invalidarPendientes(Long usuarioId, TipoToken tipo) {
        tokens.invalidarPendientes(usuarioId, tipo, LocalDateTime.now());
    }

    @Transactional(readOnly = true)
    public boolean vigentePara(String valor, Long usuarioId, TipoToken tipo) {
        return tokens.existsByHashTokenAndUsuarioIdAndTipoAndUsadoEnIsNullAndExpiraEnAfter(
                hash(valor), usuarioId, tipo, LocalDateTime.now());
    }

    @Transactional(readOnly = true)
    public long segundosDeEspera(Long usuarioId, TipoToken tipo, Duration enfriamiento) {
        return tokens.findFirstByUsuarioIdAndTipoOrderByCreadoEnDesc(usuarioId, tipo)
                .map(t -> Duration.between(LocalDateTime.now(), t.getCreadoEn().plus(enfriamiento)).toSeconds() + 1)
                .filter(s -> s > 0)
                .orElse(0L);
    }

    static String hash(String valor) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(valor.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
