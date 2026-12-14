package com.lab.prestamo_equipos_backend.smoke;

import com.jayway.jsonpath.JsonPath;
import com.lab.prestamo_equipos_backend.adapters.out.persistence.PostgresTestcontainerConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(PostgresTestcontainerConfig.class)
class SmokeIntegradoTest {

    @Autowired
    private MockMvc mockMvc;

    private record SesionCsrf(MockHttpSession session, String headerName, String token) {
    }

    private SesionCsrf iniciarSesion(String username, String password) throws Exception {
        var csrf1 = mockMvc.perform(get("/api/csrf"))
                .andExpect(status().isOk())
                .andReturn();
        MockHttpSession session = (MockHttpSession) csrf1.getRequest().getSession(false);
        String headerName = JsonPath.read(csrf1.getResponse().getContentAsString(), "$.headerName");
        String token1 = JsonPath.read(csrf1.getResponse().getContentAsString(), "$.token");

        var login = mockMvc.perform(post("/api/auth/login")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header(headerName, token1)
                        .content("""
                                {"username":"%s","password":"%s"}
                                """.formatted(username, password)))
                .andExpect(status().isOk())
                .andReturn();
        session = (MockHttpSession) login.getRequest().getSession(false);

        var csrf2 = mockMvc.perform(get("/api/csrf").session(session))
                .andExpect(status().isOk())
                .andReturn();
        String token2 = JsonPath.read(csrf2.getResponse().getContentAsString(), "$.token");
        return new SesionCsrf(session, headerName, token2);
    }

    @Test
    void healthYCicloCompletoReservaAprobacionEntregaDevolucionEnPostgresReal() throws Exception {
        // 1. Healthcheck real con conexion a PostgreSQL
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.database").value("UP"));

        // 2. LABORATORISTA crea una unidad de equipo
        var lab = iniciarSesion("laboratorista1", "demo-laboratorista-1");
        var equipoRes = mockMvc.perform(post("/api/equipos")
                        .session(lab.session())
                        .header(lab.headerName(), lab.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"Proyector Smoke 01","tipo":"Proyector","descripcion":"Auditorio"}
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        String unidadId = JsonPath.read(equipoRes.getResponse().getContentAsString(), "$.id");

        // 3. SOLICITANTE crea solicitud para periodo vigente
        var sol = iniciarSesion("solicitante1", "demo-solicitante-1");
        var fmt = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
        String inicio = LocalDateTime.now().minusMinutes(5).withNano(0).format(fmt);
        String fin = LocalDateTime.now().plusHours(2).withNano(0).format(fmt);

        var solRes = mockMvc.perform(post("/api/solicitudes")
                        .session(sol.session())
                        .header(sol.headerName(), sol.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"unidadId":"%s","inicio":"%s","fin":"%s","motivo":"Smoke E2E"}
                                """.formatted(unidadId, inicio, fin)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andReturn();
        String solicitudId = JsonPath.read(solRes.getResponse().getContentAsString(), "$.id");

        // 4. LABORATORISTA aprueba, entrega y registra devolucion
        mockMvc.perform(post("/api/solicitudes/{id}/aprobar", solicitudId)
                        .session(lab.session())
                        .header(lab.headerName(), lab.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("APROBADA"));

        mockMvc.perform(post("/api/solicitudes/{id}/entregar", solicitudId)
                        .session(lab.session())
                        .header(lab.headerName(), lab.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ENTREGADA"));

        mockMvc.perform(post("/api/solicitudes/{id}/devolver", solicitudId)
                        .session(lab.session())
                        .header(lab.headerName(), lab.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("DEVUELTA"))
                .andExpect(jsonPath("$.devueltaEn").isNotEmpty());

        // 5. Verificar detalle e historial completo persistido en PostgreSQL
        mockMvc.perform(get("/api/solicitudes/{id}", solicitudId).session(sol.session()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("DEVUELTA"))
                .andExpect(jsonPath("$.historial.length()").value(4));
    }
}
