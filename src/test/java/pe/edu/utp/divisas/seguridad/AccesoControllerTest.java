package pe.edu.utp.divisas.seguridad;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.utp.divisas.bancos.CuentaBancariaController;
import pe.edu.utp.divisas.bancos.CuentaBancariaService;
import pe.edu.utp.divisas.ordenes.ConversionController;
import pe.edu.utp.divisas.ordenes.HistorialController;
import pe.edu.utp.divisas.ordenes.OperacionOrchestrator;
import pe.edu.utp.divisas.usuarios.ConsentimientoService;
import pe.edu.utp.divisas.usuarios.PerfilController;
import pe.edu.utp.divisas.usuarios.PreferenciaService;
import pe.edu.utp.divisas.usuarios.UsuarioAdminController;
import pe.edu.utp.divisas.usuarios.UsuarioAdminService;
import pe.edu.utp.divisas.usuarios.UsuarioController;
import pe.edu.utp.divisas.usuarios.UsuarioService;

@WebMvcTest({HistorialController.class, UsuarioController.class, ConversionController.class, AuthController.class,
        CuentaBancariaController.class, UsuarioAdminController.class, PerfilController.class})
@Import(SecurityConfig.class)
class AccesoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OperacionOrchestrator orchestrator;

    @MockitoBean
    private UsuarioService usuarioService;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private CuentaBancariaService cuentaBancariaService;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @MockitoBean
    private RecuperacionAccesoService recuperacionAcceso;

    @MockitoBean
    private VerificacionCorreoService verificacionCorreo;

    @MockitoBean
    private UsuarioAdminService usuarioAdminService;

    @MockitoBean
    private EventoSeguridadService eventoSeguridadService;

    @MockitoBean
    private PreferenciaService preferenciaService;

    @MockitoBean
    private ConsentimientoService consentimientoService;

    @Test
    void historialSinTokenDevuelve401() throws Exception {
        mockMvc.perform(get("/api/v1/usuarios/5/historial"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value("NO_AUTENTICADO"));
        verifyNoInteractions(orchestrator);
    }

    @Test
    void historialPropioDevuelve200() throws Exception {
        when(orchestrator.consultarHistorial(5L)).thenReturn(List.of());
        mockMvc.perform(get("/api/v1/usuarios/5/historial").with(jwt().jwt(j -> j.subject("5"))))
                .andExpect(status().isOk());
    }

    @Test
    void historialDeOtroUsuarioDevuelve403() throws Exception {
        mockMvc.perform(get("/api/v1/usuarios/6/historial").with(jwt().jwt(j -> j.subject("5"))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("ACCESO_DENEGADO"));
        verifyNoInteractions(orchestrator);
    }

    @Test
    void perfilDeOtroUsuarioDevuelve403() throws Exception {
        mockMvc.perform(get("/api/v1/usuarios/6").with(jwt().jwt(j -> j.subject("5"))))
                .andExpect(status().isForbidden());
        verifyNoInteractions(usuarioService);
    }

    @Test
    void conversionConUsuarioSinTokenDevuelve401() throws Exception {
        mockMvc.perform(post("/api/v1/conversiones/referencial").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"monto\":10,\"monedaOrigen\":\"USD\",\"monedaDestino\":\"PEN\",\"usuarioId\":5}"))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(orchestrator);
    }

    @Test
    void conversionConOtroUsuarioDevuelve403() throws Exception {
        mockMvc.perform(post("/api/v1/conversiones/referencial").contentType(MediaType.APPLICATION_JSON)
                        .with(jwt().jwt(j -> j.subject("7")))
                        .content("{\"monto\":10,\"monedaOrigen\":\"USD\",\"monedaDestino\":\"PEN\",\"usuarioId\":5}"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(orchestrator);
    }

    @Test
    void registroEsPublicoYExigeContrasenaMinima() throws Exception {
        mockMvc.perform(post("/api/v1/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Lucia Quispe Flores\",\"email\":\"lucia.quispe@gmail.com\",\"password\":\"abc1234\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("REQUEST_INVALIDO"));
        verifyNoInteractions(authService);
    }

    @Test
    void meSinTokenDevuelve401() throws Exception {
        mockMvc.perform(get("/api/v1/auth/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void cuentasBancariasSinTokenDevuelve401() throws Exception {
        mockMvc.perform(get("/api/v1/usuarios/5/cuentas-bancarias")).andExpect(status().isUnauthorized());
        verifyNoInteractions(cuentaBancariaService);
    }

    @Test
    void cuentasBancariasDeOtroUsuarioDevuelve403() throws Exception {
        mockMvc.perform(get("/api/v1/usuarios/6/cuentas-bancarias").with(jwt().jwt(j -> j.subject("5"))))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/v1/usuarios/6/cuentas-bancarias").contentType(MediaType.APPLICATION_JSON)
                        .with(jwt().jwt(j -> j.subject("5")))
                        .content("{\"flujo\":\"ENVIO\",\"moneda\":\"USD\",\"bancoId\":1,\"numeroCuenta\":\"1930012345678\","
                                + "\"cci\":\"00219300123456789012\",\"titular\":\"Lucia Quispe Flores\"}"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(cuentaBancariaService);
    }

    @Test
    void registroDeCuentaConDatosInvalidosDevuelve400() throws Exception {
        mockMvc.perform(post("/api/v1/usuarios/5/cuentas-bancarias").contentType(MediaType.APPLICATION_JSON)
                        .with(jwt().jwt(j -> j.subject("5")))
                        .content("{\"flujo\":\"ENVIO\",\"moneda\":\"USD\",\"bancoId\":1,\"numeroCuenta\":\"12\","
                                + "\"cci\":\"123\",\"titular\":\"Lucia\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("REQUEST_INVALIDO"));
        verifyNoInteractions(cuentaBancariaService);
    }

    @Test
    void registroDeCuentaValidoDevuelve201() throws Exception {
        mockMvc.perform(post("/api/v1/usuarios/5/cuentas-bancarias").contentType(MediaType.APPLICATION_JSON)
                        .with(jwt().jwt(j -> j.subject("5")))
                        .content("{\"flujo\":\"RECEPCION\",\"moneda\":\"PEN\",\"bancoId\":1,"
                                + "\"numeroCuenta\":\"1930012345678\",\"cci\":\"00219300123456789012\","
                                + "\"titular\":\"Lucia Quispe Flores\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void cambioDeContrasenaSinTokenDevuelve401() throws Exception {
        mockMvc.perform(put("/api/v1/auth/password").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"passwordActual\":\"clave1234\",\"passwordNueva\":\"nueva5678\"}"))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(authService);
    }

    @Test
    void cambioDeContrasenaConNuevaCortaDevuelve400() throws Exception {
        mockMvc.perform(put("/api/v1/auth/password").contentType(MediaType.APPLICATION_JSON)
                        .with(jwt().jwt(j -> j.subject("5")))
                        .content("{\"passwordActual\":\"clave1234\",\"passwordNueva\":\"abc\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("REQUEST_INVALIDO"));
        verifyNoInteractions(authService);
    }

    @Test
    void cambioDeContrasenaValidoDevuelve200() throws Exception {
        mockMvc.perform(put("/api/v1/auth/password").contentType(MediaType.APPLICATION_JSON)
                        .with(jwt().jwt(j -> j.subject("5")))
                        .content("{\"passwordActual\":\"clave1234\",\"passwordNueva\":\"nueva5678\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void adminSinTokenDevuelve401() throws Exception {
        mockMvc.perform(get("/api/v1/admin/usuarios")).andExpect(status().isUnauthorized());
        verifyNoInteractions(usuarioAdminService);
    }

    @Test
    void adminConRolClienteDevuelve403() throws Exception {
        mockMvc.perform(get("/api/v1/admin/usuarios").with(jwt().jwt(j -> j.subject("5"))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("ACCESO_DENEGADO"));
        mockMvc.perform(put("/api/v1/admin/usuarios/6/estado").contentType(MediaType.APPLICATION_JSON)
                        .with(jwt().jwt(j -> j.subject("5")))
                        .content("{\"estado\":\"BLOQUEADA\"}"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(usuarioAdminService);
    }

    @Test
    void adminConPermisoDeVerPuedeListarPeroNoCambiarEstado() throws Exception {
        when(usuarioAdminService.listar(null, null)).thenReturn(List.of());
        mockMvc.perform(get("/api/v1/admin/usuarios").with(jwt().jwt(j -> j.subject("1"))
                        .authorities(new SimpleGrantedAuthority("USUARIOS_VER"))))
                .andExpect(status().isOk());
        mockMvc.perform(put("/api/v1/admin/usuarios/6/estado").contentType(MediaType.APPLICATION_JSON)
                        .with(jwt().jwt(j -> j.subject("1")).authorities(new SimpleGrantedAuthority("USUARIOS_VER")))
                        .content("{\"estado\":\"BLOQUEADA\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void recuperacionDeAccesoEsPublicaYNoRevelaSiElCorreoExiste() throws Exception {
        mockMvc.perform(post("/api/v1/auth/recuperacion/solicitar").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"nadie@gmail.com\"}"))
                .andExpect(status().isOk());
        verify(recuperacionAcceso).solicitar("nadie@gmail.com");
    }

    @Test
    void restablecerExigeContrasenaDeAlMenos8Caracteres() throws Exception {
        mockMvc.perform(post("/api/v1/auth/recuperacion/restablecer").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"abc\",\"passwordNueva\":\"corta\"}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(recuperacionAcceso);
    }

    @Test
    void cerrarSesionYReenviarVerificacionExigenToken() throws Exception {
        mockMvc.perform(post("/api/v1/auth/logout")).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/v1/auth/verificacion-correo/reenviar")).andExpect(status().isUnauthorized());
        verifyNoInteractions(authService, verificacionCorreo);
    }

    @Test
    void preferenciasYConsentimientosDeOtroUsuarioDevuelven403() throws Exception {
        mockMvc.perform(get("/api/v1/usuarios/6/preferencias").with(jwt().jwt(j -> j.subject("5"))))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/usuarios/6/consentimientos").with(jwt().jwt(j -> j.subject("5"))))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/usuarios/6/eventos-seguridad").with(jwt().jwt(j -> j.subject("5"))))
                .andExpect(status().isForbidden());
        verifyNoInteractions(preferenciaService, consentimientoService, eventoSeguridadService);
    }
}
