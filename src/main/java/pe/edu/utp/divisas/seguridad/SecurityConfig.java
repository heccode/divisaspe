package pe.edu.utp.divisas.seguridad;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import pe.edu.utp.divisas.transversales.ApiError;
import pe.edu.utp.divisas.usuarios.Permiso;
import pe.edu.utp.divisas.usuarios.Rol;

@Configuration
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain filtros(HttpSecurity http, ObjectMapper json) throws Exception {
        AuthenticationEntryPoint noAutenticado = (req, res, e) -> escribir(res, json, HttpServletResponse.SC_UNAUTHORIZED,
                new ApiError("NO_AUTENTICADO", "Tu sesion no es valida o expiro. Inicia sesion de nuevo."));
        AccessDeniedHandler denegado = (req, res, e) -> escribir(res, json, HttpServletResponse.SC_FORBIDDEN,
                new ApiError("ACCESO_DENEGADO", "No tienes permiso para acceder a este recurso."));

        http.csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(a -> a
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/auth/registro", "/api/v1/auth/login",
                                "/api/v1/auth/recuperacion/solicitar", "/api/v1/auth/recuperacion/restablecer",
                                "/api/v1/auth/verificacion-correo/confirmar").permitAll()
                        .requestMatchers("/api/v1/admin/politica-precios", "/api/v1/admin/mercado/**")
                        .hasAuthority(Permiso.MERCADO_GESTIONAR.name())
                        .requestMatchers(HttpMethod.GET, "/api/v1/admin/**")
                        .hasAnyAuthority(Permiso.USUARIOS_VER.name(), Permiso.EVENTOS_SEGURIDAD_VER.name())
                        .requestMatchers(HttpMethod.PUT, "/api/v1/admin/usuarios/*/estado")
                        .hasAuthority(Permiso.USUARIOS_CAMBIAR_ESTADO.name())
                        .requestMatchers(HttpMethod.PUT, "/api/v1/admin/usuarios/*/rol")
                        .hasAuthority(Permiso.ROLES_ASIGNAR.name())
                        .requestMatchers("/api/v1/admin/**").denyAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/tipo-cambio", "/api/v1/divisas",
                                "/api/v1/ruc/*", "/api/v1/evidencias/**", "/api/v1/mercado/**",
                                "/api/v1/cotizaciones/tasas-ofrecidas").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/conversiones/referencial",
                                "/api/v1/cotizaciones/referencial", "/api/v1/cotizaciones/oferta").permitAll()
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .anyRequest().authenticated())
                .oauth2ResourceServer(o -> o.jwt(j -> j.jwtAuthenticationConverter(convertidorJwt()))
                        .authenticationEntryPoint(noAutenticado)
                        .accessDeniedHandler(denegado))
                .exceptionHandling(e -> e.authenticationEntryPoint(noAutenticado).accessDeniedHandler(denegado));
        return http.build();
    }

    // Los permisos salen del rol del token, que SesionVigenteValidator contrasta con el rol vigente en base de datos.
    static JwtAuthenticationConverter convertidorJwt() {
        JwtAuthenticationConverter convertidor = new JwtAuthenticationConverter();
        convertidor.setJwtGrantedAuthoritiesConverter(jwt -> {
            String claim = jwt.getClaimAsString(JwtService.CLAIM_ROL);
            if (claim == null) {
                return List.of();
            }
            try {
                Rol rol = Rol.valueOf(claim);
                List<GrantedAuthority> autoridades = new ArrayList<>();
                autoridades.add(new SimpleGrantedAuthority("ROLE_" + rol.name()));
                rol.permisos().forEach(p -> autoridades.add(new SimpleGrantedAuthority(p.name())));
                return autoridades;
            } catch (IllegalArgumentException e) {
                return List.of();
            }
        });
        return convertidor;
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource(
            @Value("${seguridad.cors.origenes}") String origenes) {
        CorsConfiguration config = new CorsConfiguration();
        List<String> patrones = Arrays.stream(origenes.split(",")).map(String::trim).filter(o -> !o.isEmpty()).toList();
        config.setAllowedOriginPatterns(patrones);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setMaxAge(3600L);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }

    private static void escribir(HttpServletResponse res, ObjectMapper json, int status, ApiError error)
            throws java.io.IOException {
        res.setStatus(status);
        res.setContentType(MediaType.APPLICATION_JSON_VALUE);
        res.setCharacterEncoding("UTF-8");
        json.writeValue(res.getWriter(), error);
    }
}
