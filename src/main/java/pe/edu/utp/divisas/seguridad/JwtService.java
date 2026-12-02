package pe.edu.utp.divisas.seguridad;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;
import pe.edu.utp.divisas.usuarios.Rol;

@Component
public class JwtService {

    public static final String CLAIM_ROL = "rol";

    private static final String EMISOR = "divisape";

    private final JwtEncoder encoder;
    private final Duration vigencia;

    public JwtService(JwtEncoder encoder, @Value("${seguridad.jwt.expiracion-minutos}") long expiracionMinutos) {
        this.encoder = encoder;
        this.vigencia = Duration.ofMinutes(expiracionMinutos);
    }

    public TokenEmitido emitir(Long usuarioId, Rol rol) {
        Instant ahora = Instant.now();
        Instant expira = ahora.plus(vigencia);
        String id = UUID.randomUUID().toString();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(EMISOR)
                .subject(String.valueOf(usuarioId))
                .id(id)
                .claim(CLAIM_ROL, rol.name())
                .issuedAt(ahora)
                .expiresAt(expira)
                .build();
        String token = encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();
        return new TokenEmitido(token, id, expira);
    }

    public record TokenEmitido(String token, String id, Instant expira) {
    }
}
