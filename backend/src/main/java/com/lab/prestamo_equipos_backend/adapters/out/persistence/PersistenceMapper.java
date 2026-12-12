package com.lab.prestamo_equipos_backend.adapters.out.persistence;

import com.lab.prestamo_equipos_backend.domain.EquipoUnidad;
import com.lab.prestamo_equipos_backend.domain.EstadoSolicitud;
import com.lab.prestamo_equipos_backend.domain.EstadoUnidad;
import com.lab.prestamo_equipos_backend.domain.HistorialEstado;
import com.lab.prestamo_equipos_backend.domain.PeriodoReserva;
import com.lab.prestamo_equipos_backend.domain.SolicitudPrestamo;

import java.util.Comparator;
import java.util.List;

final class PersistenceMapper {

    private PersistenceMapper() {
    }

    static EquipoUnidadEntity toEntity(EquipoUnidad u) {
        return new EquipoUnidadEntity(u.id(), u.nombre(), u.tipo(), u.descripcion(), u.estado().name());
    }

    static EquipoUnidad toDomain(EquipoUnidadEntity e) {
        return new EquipoUnidad(
                e.getId(),
                e.getNombre(),
                e.getTipo(),
                e.getDescripcion(),
                EstadoUnidad.valueOf(e.getEstado())
        );
    }

    static SolicitudPrestamoEntity toEntity(SolicitudPrestamo s) {
        var entity = new SolicitudPrestamoEntity(
                s.id(),
                s.unidadId(),
                s.solicitanteUsername(),
                s.periodo().inicio(),
                s.periodo().fin(),
                s.motivo(),
                s.estado().name(),
                s.creadaEn(),
                s.aprobadaEn(),
                s.rechazadaEn(),
                s.canceladaEn(),
                s.entregadaEn(),
                s.devueltaEn()
        );
        for (HistorialEstado h : s.historial()) {
            entity.agregarHistorial(new HistorialEstadoEntity(
                    h.id(),
                    entity,
                    h.estadoAnterior() == null ? null : h.estadoAnterior().name(),
                    h.estadoNuevo().name(),
                    h.actorUsername(),
                    h.fechaHora(),
                    h.observacion()
            ));
        }
        return entity;
    }

    static SolicitudPrestamo toDomain(SolicitudPrestamoEntity e) {
        List<HistorialEstado> historial = e.getHistorial().stream()
                .sorted(Comparator.comparing(HistorialEstadoEntity::getFechaHora))
                .map(h -> new HistorialEstado(
                        h.getId(),
                        e.getId(),
                        h.getEstadoAnterior() == null ? null : EstadoSolicitud.valueOf(h.getEstadoAnterior()),
                        EstadoSolicitud.valueOf(h.getEstadoNuevo()),
                        h.getActorUsername(),
                        h.getFechaHora(),
                        h.getObservacion()
                ))
                .toList();

        return new SolicitudPrestamo(
                e.getId(),
                e.getUnidadId(),
                e.getSolicitanteUsername(),
                new PeriodoReserva(e.getInicio(), e.getFin()),
                e.getMotivo(),
                EstadoSolicitud.valueOf(e.getEstado()),
                e.getCreadaEn(),
                e.getAprobadaEn(),
                e.getRechazadaEn(),
                e.getCanceladaEn(),
                e.getEntregadaEn(),
                e.getDevueltaEn(),
                historial
        );
    }
}
