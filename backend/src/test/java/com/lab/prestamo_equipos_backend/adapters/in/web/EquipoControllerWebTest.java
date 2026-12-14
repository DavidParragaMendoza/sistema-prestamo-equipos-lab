package com.lab.prestamo_equipos_backend.adapters.in.web;

import com.lab.prestamo_equipos_backend.adapters.security.SecurityConfig;
import com.lab.prestamo_equipos_backend.domain.EquipoDisponibilidad;
import com.lab.prestamo_equipos_backend.domain.EquipoUnidad;
import com.lab.prestamo_equipos_backend.domain.EstadoUnidad;
import com.lab.prestamo_equipos_backend.domain.RecursoNoEncontradoException;
import com.lab.prestamo_equipos_backend.ports.in.GestionEquiposUseCase;
import com.lab.prestamo_equipos_backend.ports.out.HealthCheckPort;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {EquipoController.class, HealthController.class})
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
class EquipoControllerWebTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GestionEquiposUseCase equiposUseCase;

    @MockitoBean
    private HealthCheckPort healthCheckPort;

    @Test
    void healthEsPublicoYReportaEstadoDeBaseDeDatos() throws Exception {
        when(healthCheckPort.baseDeDatosDisponible()).thenReturn(true);

        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.database").value("UP"));
    }

    @Test
    void anonimoEnEquiposRecibe401() throws Exception {
        mockMvc.perform(get("/api/equipos"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "solicitante1", roles = "SOLICITANTE")
    void solicitanteNoPuedeCrearUnidadYRecibe403() throws Exception {
        mockMvc.perform(post("/api/equipos")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"Laptop 01","tipo":"Laptop","descripcion":"Lab A"}
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "laboratorista1", roles = "LABORATORISTA")
    void laboratoristaCreaUnidadYListaDisponibilidad() throws Exception {
        var id = UUID.randomUUID();
        var unidad = new EquipoUnidad(id, "Laptop 01", "Laptop", "Lab A", EstadoUnidad.ACTIVA);
        when(equiposUseCase.crearUnidad("Laptop 01", "Laptop", "Lab A")).thenReturn(unidad);
        when(equiposUseCase.listarUnidades(null, null)).thenReturn(List.of(new EquipoDisponibilidad(unidad, true)));

        mockMvc.perform(post("/api/equipos")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"Laptop 01","tipo":"Laptop","descripcion":"Lab A"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.estado").value("ACTIVA"));

        mockMvc.perform(get("/api/equipos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].disponible").value(true));
    }

    @Test
    @WithMockUser(username = "laboratorista1", roles = "LABORATORISTA")
    void validacionYNoEncontradoDevuelven400Y404Explicitos() throws Exception {
        mockMvc.perform(post("/api/equipos")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"","tipo":"Laptop"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        var idInexistente = UUID.randomUUID();
        when(equiposUseCase.cambiarEstadoUnidad(eq(idInexistente), any()))
                .thenThrow(new RecursoNoEncontradoException("No existe"));

        mockMvc.perform(patch("/api/equipos/{id}/estado", idInexistente)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"estado":"FUERA_DE_SERVICIO"}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
