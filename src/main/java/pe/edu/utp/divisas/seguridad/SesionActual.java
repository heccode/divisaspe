package pe.edu.utp.divisas.seguridad;

import org.springframework.security.oauth2.jwt.Jwt;

public final class SesionActual {

    private SesionActual() {
    }

    public static Long usuarioId(Jwt jwt) {
        if (jwt == null) {
            throw new NoAutenticadoException();
        }
        return Long.valueOf(jwt.getSubject());
    }

    public static void exigirPropietario(Jwt jwt, Long usuarioId) {
        if (!usuarioId(jwt).equals(usuarioId)) {
            throw new AccesoDenegadoException();
        }
    }

    public static String sesionId(Jwt jwt) {
        if (jwt == null) {
            throw new NoAutenticadoException();
        }
        return jwt.getId();
    }
}
