package com.lab.prestamo_equipos_backend.adapters.out.persistence;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "solicitudes_prestamo")
public class SolicitudPrestamoEntity {

    @Id
    private UUID id;

    @Column(name = "unidad_id", nullable = false)
    private UUID unidadId;

    @Column(name = "solicitante_username", nullable = false, length = 80)
    private String solicitanteUsername;

    @Column(nullable = false)
    private LocalDateTime inicio;

    @Column(nullable = false)
    private LocalDateTime fin;

    @Column(columnDefinition = "TEXT")
    private String motivo;

    @Column(nullable = false, length = 30)
    private String estado;

    @Column(name = "creada_en", nullable = false)
    private LocalDateTime creadaEn;

    @Column(name = "aprobada_en")
    private LocalDateTime aprobadaEn;

    @Column(name = "rechazada_en")
    private LocalDateTime rechazadaEn;

    @Column(name = "cancelada_en")
    private LocalDateTime canceladaEn;

    @Column(name = "entregada_en")
    private LocalDateTime entregadaEn;

    @Column(name = "devuelta_en")
    private LocalDateTime devueltaEn;

    @OneToMany(mappedBy = "solicitud", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("fechaHora ASC")
    private List<HistorialEstadoEntity> historial = new ArrayList<>();

    protected SolicitudPrestamoEntity() {
    }

    public SolicitudPrestamoEntity(
            UUID id,
            UUID unidadId,
            String solicitanteUsername,
            LocalDateTime inicio,
            LocalDateTime fin,
            String motivo,
            String estado,
            LocalDateTime creadaEn,
            LocalDateTime aprobadaEn,
            LocalDateTime rechazadaEn,
            LocalDateTime canceladaEn,
            LocalDateTime entregadaEn,
            LocalDateTime devueltaEn
    ) {
        this.id = id;
        this.unidadId = unidadId;
        this.solicitanteUsername = solicitanteUsername;
        this.inicio = inicio;
        this.fin = fin;
        this.motivo = motivo;
        this.estado = estado;
        this.creadaEn = creadaEn;
        this.aprobadaEn = aprobadaEn;
        this.rechazadaEn = rechazadaEn;
        this.canceladaEn = canceladaEn;
        this.entregadaEn = entregadaEn;
        this.devueltaEn = devueltaEn;
    }

    public void agregarHistorial(HistorialEstadoEntity entrada) {
        this.historial.add(entrada);
    }

    public UUID getId() {
        return id;
    }

    public UUID getUnidadId() {
        return unidadId;
    }

    public String getSolicitanteUsername() {
        return solicitanteUsername;
    }

    public LocalDateTime getInicio() {
        return inicio;
    }

    public LocalDateTime getFin() {
        return fin;
    }

    public String getMotivo() {
        return motivo;
    }

    public String getEstado() {
        return estado;
    }

    public LocalDateTime getCreadaEn() {
        return creadaEn;
    }

    public LocalDateTime getAprobadaEn() {
        return aprobadaEn;
    }

    public LocalDateTime getRechazadaEn() {
        return rechazadaEn;
    }

    public LocalDateTime getCanceladaEn() {
        return canceladaEn;
    }

    public LocalDateTime getEntregadaEn() {
        return entregadaEn;
    }

    public LocalDateTime getDevueltaEn() {
        return devueltaEn;
    }

    public List<HistorialEstadoEntity> getHistorial() {
        return historial;
    }
}
