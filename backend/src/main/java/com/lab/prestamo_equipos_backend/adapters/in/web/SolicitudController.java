package com.lab.prestamo_equipos_backend.adapters.in.web;

import com.lab.prestamo_equipos_backend.adapters.in.web.dto.SolicitudDtos.CrearSolicitudRequest;
import com.lab.prestamo_equipos_backend.adapters.in.web.dto.SolicitudDtos.SolicitudResponse;
import com.lab.prestamo_equipos_backend.domain.EstadoSolicitud;
import com.lab.prestamo_equipos_backend.domain.FiltroSolicitudes;
import com.lab.prestamo_equipos_backend.domain.RolUsuario;
import com.lab.prestamo_equipos_backend.ports.in.GestionSolicitudesUseCase;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/solicitudes")
public class SolicitudController {

    private final GestionSolicitudesUseCase solicitudesUseCase;

    public SolicitudController(GestionSolicitudesUseCase solicitudesUseCase) {
        this.solicitudesUseCase = solicitudesUseCase;
    }

    @PostMapping
    public ResponseEntity<SolicitudResponse> crear(
            @Valid @RequestBody CrearSolicitudRequest request,
            Authentication authentication
    ) {
        var creada = solicitudesUseCase.crearSolicitud(
                request.unidadId(),
                authentication.getName(),
                request.inicio(),
                request.fin(),
                request.motivo()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(SolicitudResponse.from(creada));
    }

    @GetMapping
    public List<SolicitudResponse> listar(
            @RequestParam(required = false) EstadoSolicitud estado,
            @RequestParam(required = false) UUID unidadId,
            @RequestParam(required = false) String solicitante,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta,
            Authentication authentication
    ) {
        if (esLaboratorista(authentication)) {
            var filtro = new FiltroSolicitudes(estado, unidadId, solicitante, desde, hasta);
            return solicitudesUseCase.listarTodas(filtro).stream()
                    .map(SolicitudResponse::from)
                    .toList();
        }
        return solicitudesUseCase.listarPropias(authentication.getName(), estado).stream()
                .map(SolicitudResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    public SolicitudResponse obtenerDetalle(@PathVariable UUID id, Authentication authentication) {
        var rol = esLaboratorista(authentication) ? RolUsuario.LABORATORISTA : RolUsuario.SOLICITANTE;
        var detalle = solicitudesUseCase.obtenerDetalle(id, authentication.getName(), rol);
        return SolicitudResponse.from(detalle);
    }

    @PostMapping("/{id}/cancelar")
    public SolicitudResponse cancelar(@PathVariable UUID id, Authentication authentication) {
        return SolicitudResponse.from(solicitudesUseCase.cancelarSolicitud(id, authentication.getName()));
    }

    @PostMapping("/{id}/aprobar")
    public SolicitudResponse aprobar(@PathVariable UUID id, Authentication authentication) {
        return SolicitudResponse.from(solicitudesUseCase.aprobarSolicitud(id, authentication.getName()));
    }

    @PostMapping("/{id}/rechazar")
    public SolicitudResponse rechazar(@PathVariable UUID id, Authentication authentication) {
        return SolicitudResponse.from(solicitudesUseCase.rechazarSolicitud(id, authentication.getName()));
    }

    @PostMapping("/{id}/entregar")
    public SolicitudResponse entregar(@PathVariable UUID id, Authentication authentication) {
        return SolicitudResponse.from(solicitudesUseCase.registrarEntrega(id, authentication.getName()));
    }

    @PostMapping("/{id}/devolver")
    public SolicitudResponse devolver(@PathVariable UUID id, Authentication authentication) {
        return SolicitudResponse.from(solicitudesUseCase.registrarDevolucion(id, authentication.getName()));
    }

    private boolean esLaboratorista(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_LABORATORISTA"::equals);
    }
}
