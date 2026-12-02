package pe.edu.utp.divisas.usuarios;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// Crea el primer administrador solo si ADMIN_EMAIL y ADMIN_PASSWORD estan definidos y el correo no existe.
@Component
public class AdministradorInicial implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdministradorInicial.class);

    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String password;
    private final String nombre;

    public AdministradorInicial(UsuarioRepository usuarios, PasswordEncoder passwordEncoder,
                                @Value("${seguridad.admin.email:}") String email,
                                @Value("${seguridad.admin.password:}") String password,
                                @Value("${seguridad.admin.nombre:Administrador}") String nombre) {
        this.usuarios = usuarios;
        this.passwordEncoder = passwordEncoder;
        this.email = email;
        this.password = password;
        this.nombre = nombre;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (email.isBlank() || password.isBlank()) {
            return;
        }
        if (password.length() < 8) {
            log.warn("ADMIN_PASSWORD tiene menos de 8 caracteres: no se crea el administrador inicial.");
            return;
        }
        String correo = UsuarioService.normalizarEmail(email);
        if (usuarios.existsByEmail(correo)) {
            return;
        }
        Usuario admin = new Usuario(nombre.trim(), correo, null, passwordEncoder.encode(password));
        admin.asignarRol(Rol.ADMINISTRADOR);
        admin.verificarCorreo();
        usuarios.save(admin);
        log.info("Administrador inicial creado para {}", correo);
    }
}
