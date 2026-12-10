package com.lab.prestamo_equipos_backend.adapters.in.web;

import com.lab.prestamo_equipos_backend.adapters.in.web.dto.EquipoDtos.CambiarEstadoRequest;
import com.lab.prestamo_equipos_backend.adapters.in.web.dto.EquipoDtos.EquipoDisponibilidadResponse;
import com.lab.prestamo_equipos_backend.adapters.in.web.dto.EquipoDtos.EquipoRequest;
import com.lab.prestamo_equipos_backend.adapters.in.web.dto.EquipoDtos.EquipoResponse;
import com.lab.prestamo_equipos_backend.ports.in.GestionEquiposUseCase;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/equipos")
public class EquipoController {

    private final GestionEquiposUseCase equiposUseCase;

    public EquipoController(GestionEquiposUseCase equiposUseCase) {
        this.equiposUseCase = equiposUseCase;
    }

    @GetMapping
    public List<EquipoDisponibilidadResponse> listar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta
    ) {
        return equiposUseCase.listarUnidades(desde, hasta).stream()
                .map(EquipoDisponibilidadResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    public EquipoResponse obtener(@PathVariable UUID id) {
        return EquipoResponse.from(equiposUseCase.obtenerUnidad(id));
    }

    @PostMapping
    public ResponseEntity<EquipoResponse> crear(@Valid @RequestBody EquipoRequest request) {
        var creada = equiposUseCase.crearUnidad(request.nombre(), request.tipo(), request.descripcion());
        return ResponseEntity.status(HttpStatus.CREATED).body(EquipoResponse.from(creada));
    }

    @PutMapping("/{id}")
    public EquipoResponse actualizar(@PathVariable UUID id, @Valid @RequestBody EquipoRequest request) {
        var actualizada = equiposUseCase.actualizarUnidad(id, request.nombre(), request.tipo(), request.descripcion());
        return EquipoResponse.from(actualizada);
    }

    @PatchMapping("/{id}/estado")
    public EquipoResponse cambiarEstado(@PathVariable UUID id, @Valid @RequestBody CambiarEstadoRequest request) {
        var actualizada = equiposUseCase.cambiarEstadoUnidad(id, request.estado());
        return EquipoResponse.from(actualizada);
    }
}
