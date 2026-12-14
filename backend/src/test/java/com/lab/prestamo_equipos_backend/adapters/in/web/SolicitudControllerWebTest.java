package com.lab.prestamo_equipos_backend.adapters.in.web;

import com.lab.prestamo_equipos_backend.adapters.security.SecurityConfig;
import com.lab.prestamo_equipos_backend.domain.AccesoDenegadoDominioException;
import com.lab.prestamo_equipos_backend.domain.ConflictoNegocioException;
import com.lab.prestamo_equipos_backend.domain.EstadoSolicitud;
import com.lab.prestamo_equipos_backend.domain.PeriodoReserva;
import com.lab.prestamo_equipos_backend.domain.RolUsuario;
import com.lab.prestamo_equipos_backend.domain.SolicitudPrestamo;
import com.lab.prestamo_equipos_backend.ports.in.GestionSolicitudesUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = SolicitudController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
class SolicitudControllerWebTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GestionSolicitudesUseCase solicitudesUseCase;

    private SolicitudPrestamo muestra(UUID id, UUID unidadId, String solicitante, EstadoSolicitud estado) {
        var inicio = LocalDateTime.of(2026, 12, 11, 10, 0);
        var fin = LocalDateTime.of(2026, 12, 11, 12, 0);
        return new SolicitudPrestamo(
                id, unidadId, solicitante, new PeriodoReserva(inicio, fin), "Practica",
                estado, inicio.minusHours(2), null, null, null, null, null, List.of()
        );
    }

    @Test
    void anonimoRecibe401EnSolicitudes() throws Exception {
        mockMvc.perform(get("/api/solicitudes"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "solicitante1", roles = "SOLICITANTE")
    void creaSolicitudDerivandoPropietarioDeSesionEIgnorandoUserIdCliente() throws Exception {
        var unidadId = UUID.randomUUID();
        var solId = UUID.randomUUID();
        var creada = muestra(solId, unidadId, "solicitante1", EstadoSolicitud.PENDIENTE);

        when(solicitudesUseCase.crearSolicitud(eq(unidadId), eq("solicitante1"), any(), any(), eq("Practica")))
                .thenReturn(creada);

        mockMvc.perform(post("/api/solicitudes")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "unidadId":"%s",
                                  "userId":"otro-usuario-malicioso",
                                  "inicio":"2026-12-11T10:00:00",
                                  "fin":"2026-12-11T12:00:00",
                                  "motivo":"Practica"
                                }
                                """.formatted(unidadId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.solicitanteUsername").value("solicitante1"))
                .andExpect(jsonPath("$.estado").value("PENDIENTE"));

        verify(solicitudesUseCase).crearSolicitud(eq(unidadId), eq("solicitante1"), any(), any(), eq("Practica"));
    }

    @Test
    @WithMockUser(username = "solicitante1", roles = "SOLICITANTE")
    void solicitanteRecibe403AlAprobarOAlConsultarSolicitudAjena() throws Exception {
        var solAjena = UUID.randomUUID();

        mockMvc.perform(post("/api/solicitudes/{id}/aprobar", solAjena).with(csrf()))
                .andExpect(status().isForbidden());

        when(solicitudesUseCase.obtenerDetalle(solAjena, "solicitante1", RolUsuario.SOLICITANTE))
                .thenThrow(new AccesoDenegadoDominioException("Solicitud ajena"));

        mockMvc.perform(get("/api/solicitudes/{id}", solAjena))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @WithMockUser(username = "laboratorista1", roles = "LABORATORISTA")
    void laboratoristaNoCancelaEnNombreDeSolicitanteYRecibe409AnteConflicto() throws Exception {
        var solId = UUID.randomUUID();

        mockMvc.perform(post("/api/solicitudes/{id}/cancelar", solId).with(csrf()))
                .andExpect(status().isForbidden());

        when(solicitudesUseCase.aprobarSolicitud(solId, "laboratorista1"))
                .thenThrow(new ConflictoNegocioException("Traslape de periodo"));

        mockMvc.perform(post("/api/solicitudes/{id}/aprobar", solId).with(csrf()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }
}
