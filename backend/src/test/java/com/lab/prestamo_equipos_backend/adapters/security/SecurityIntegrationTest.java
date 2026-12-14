package com.lab.prestamo_equipos_backend.adapters.security;

import com.jayway.jsonpath.JsonPath;
import com.lab.prestamo_equipos_backend.adapters.in.web.AuthController;
import com.lab.prestamo_equipos_backend.adapters.in.web.CsrfController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {AuthController.class, CsrfController.class})
@Import({SecurityConfig.class, SyntheticUsersConfig.class})
class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserDetailsService userDetailsService;

    @Test
    void rechazaAnonimoCon401EnRutasProtegidas() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void passwordEncoderHasheaYVerificaSinTextoPlano() {
        var user = userDetailsService.loadUserByUsername("solicitante1");
        assertNotNull(user);
        assertNotEquals("demo-solicitante-1", user.getPassword());
        assertTrue(passwordEncoder.matches("demo-solicitante-1", user.getPassword()));
    }

    @Test
    void loginRechazaSinCsrfYConCsrfInvalido() throws Exception {
        String body = """
                {"username":"solicitante1","password":"demo-solicitante-1"}
                """;

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-CSRF-TOKEN", "token-invalido")
                        .content(body))
                .andExpect(status().isForbidden());
    }

    @Test
    void loginRealConCsrfValidoCreaSesionYLogoutRenuevaCsrf() throws Exception {
        // 1. Obtener token CSRF inicial
        var csrfRes1 = mockMvc.perform(get("/api/csrf"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();
        MockHttpSession session = (MockHttpSession) csrfRes1.getRequest().getSession(false);
        assertNotNull(session);
        String headerName = JsonPath.read(csrfRes1.getResponse().getContentAsString(), "$.headerName");
        String token1 = JsonPath.read(csrfRes1.getResponse().getContentAsString(), "$.token");

        // 2. Login real con credenciales sinteticas y CSRF valido
        var loginRes = mockMvc.perform(post("/api/auth/login")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header(headerName, token1)
                        .content("""
                                {"username":"solicitante1","password":"demo-solicitante-1"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("solicitante1"))
                .andExpect(jsonPath("$.rol").value("SOLICITANTE"))
                .andReturn();
        session = (MockHttpSession) loginRes.getRequest().getSession(false);
        assertNotNull(session);

        // 3. /api/auth/me autenticado responde 200
        mockMvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("solicitante1"))
                .andExpect(jsonPath("$.rol").value("SOLICITANTE"));

        // 4. El token anterior ya no sirve tras login (rotacion/renovacion CSRF)
        mockMvc.perform(post("/api/auth/logout")
                        .session(session)
                        .header(headerName, token1))
                .andExpect(status().isForbidden());

        // 5. Obtener token CSRF renovado tras login y hacer logout
        var csrfRes2 = mockMvc.perform(get("/api/csrf").session(session))
                .andExpect(status().isOk())
                .andReturn();
        String token2 = JsonPath.read(csrfRes2.getResponse().getContentAsString(), "$.token");
        assertNotEquals(token1, token2);

        mockMvc.perform(post("/api/auth/logout")
                        .session(session)
                        .header(headerName, token2))
                .andExpect(status().isOk());

        // 6. Tras logout /api/auth/me devuelve 401
        mockMvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isUnauthorized());

        // 7. Tras logout se puede obtener un nuevo token CSRF valido para otro login
        var csrfRes3 = mockMvc.perform(get("/api/csrf"))
                .andExpect(status().isOk())
                .andReturn();
        MockHttpSession session2 = (MockHttpSession) csrfRes3.getRequest().getSession(false);
        String token3 = JsonPath.read(csrfRes3.getResponse().getContentAsString(), "$.token");

        mockMvc.perform(post("/api/auth/login")
                        .session(session2)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header(headerName, token3)
                        .content("""
                                {"username":"laboratorista1","password":"demo-laboratorista-1"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("laboratorista1"))
                .andExpect(jsonPath("$.rol").value("LABORATORISTA"));
    }

    @Test
    void loginConCredencialesIncorrectasDevuelve401() throws Exception {
        var csrfRes = mockMvc.perform(get("/api/csrf"))
                .andExpect(status().isOk())
                .andReturn();
        MockHttpSession session = (MockHttpSession) csrfRes.getRequest().getSession(false);
        String headerName = JsonPath.read(csrfRes.getResponse().getContentAsString(), "$.headerName");
        String token = JsonPath.read(csrfRes.getResponse().getContentAsString(), "$.token");

        mockMvc.perform(post("/api/auth/login")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header(headerName, token)
                        .content("""
                                {"username":"solicitante1","password":"password-erronea"}
                                """))
                .andExpect(status().isUnauthorized());
    }
}
