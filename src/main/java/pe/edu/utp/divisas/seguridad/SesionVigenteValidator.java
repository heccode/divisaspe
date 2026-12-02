package pe.edu.utp.divisas.seguridad;

import java.util.Optional;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import pe.edu.utp.divisas.usuarios.EstadoCuenta;
import pe.edu.utp.divisas.usuarios.Usuario;
import pe.edu.utp.divisas.usuarios.UsuarioRepository;

// Un JWT firmado no basta: debe seguir existiendo su sesion, la cuenta debe poder operar y el rol no debe haber cambiado.
@Component
public class SesionVigenteValidator implements OAuth2TokenValidator<Jwt> {

    private static final OAuth2Error ERROR = new OAuth2Error("invalid_token", "La sesion no es valida.", null);

    private final SesionService sesiones;
    private final UsuarioRepository usuarios;

    public SesionVigenteValidator(SesionService sesiones, UsuarioRepository usuarios) {
        this.sesiones = sesiones;
        this.usuarios = usuarios;
    }

    @Override
    public OAuth2TokenValidatorResult validate(Jwt jwt) {
        if (!sesiones.esVigente(jwt.getId())) {
            return OAuth2TokenValidatorResult.failure(ERROR);
        }
        Optional<Usuario> usuario = parsearId(jwt.getSubject()).flatMap(usuarios::findById);
        boolean valido = usuario.isPresent()
                && (usuario.get().getEstado() == EstadoCuenta.ACTIVA
                        || usuario.get().getEstado() == EstadoCuenta.PENDIENTE_VERIFICACION)
                && usuario.get().getRol().name().equals(jwt.getClaimAsString(JwtService.CLAIM_ROL));
        return valido ? OAuth2TokenValidatorResult.success() : OAuth2TokenValidatorResult.failure(ERROR);
    }

    private static Optional<Long> parsearId(String sujeto) {
        try {
            return Optional.of(Long.valueOf(sujeto));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }
}
