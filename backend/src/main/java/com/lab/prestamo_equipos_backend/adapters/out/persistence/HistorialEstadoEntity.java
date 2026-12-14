package com.lab.prestamo_equipos_backend.adapters.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "historial_estados")
public class HistorialEstadoEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "solicitud_id", nullable = false)
    private SolicitudPrestamoEntity solicitud;

    @Column(name = "estado_anterior", length = 30)
    private String estadoAnterior;

    @Column(name = "estado_nuevo", nullable = false, length = 30)
    private String estadoNuevo;

    @Column(name = "actor_username", nullable = false, length = 80)
    private String actorUsername;

    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;

    @Column(columnDefinition = "TEXT")
    private String observacion;

    protected HistorialEstadoEntity() {
    }

    public HistorialEstadoEntity(
            UUID id,
            SolicitudPrestamoEntity solicitud,
            String estadoAnterior,
            String estadoNuevo,
            String actorUsername,
            LocalDateTime fechaHora,
            String observacion
    ) {
        this.id = id;
        this.solicitud = solicitud;
        this.estadoAnterior = estadoAnterior;
        this.estadoNuevo = estadoNuevo;
        this.actorUsername = actorUsername;
        this.fechaHora = fechaHora;
        this.observacion = observacion;
    }

    public UUID getId() {
        return id;
    }

    public SolicitudPrestamoEntity getSolicitud() {
        return solicitud;
    }

    public String getEstadoAnterior() {
        return estadoAnterior;
    }

    public String getEstadoNuevo() {
        return estadoNuevo;
    }

    public String getActorUsername() {
        return actorUsername;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public String getObservacion() {
        return observacion;
    }
}
