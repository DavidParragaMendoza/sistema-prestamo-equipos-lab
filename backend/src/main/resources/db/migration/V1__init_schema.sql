CREATE TABLE equipos_unidad (
    id UUID PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    tipo VARCHAR(80) NOT NULL,
    descripcion TEXT,
    estado VARCHAR(30) NOT NULL
);

CREATE TABLE solicitudes_prestamo (
    id UUID PRIMARY KEY,
    unidad_id UUID NOT NULL REFERENCES equipos_unidad(id),
    solicitante_username VARCHAR(80) NOT NULL,
    inicio TIMESTAMP NOT NULL,
    fin TIMESTAMP NOT NULL,
    motivo TEXT,
    estado VARCHAR(30) NOT NULL,
    creada_en TIMESTAMP NOT NULL,
    aprobada_en TIMESTAMP,
    rechazada_en TIMESTAMP,
    cancelada_en TIMESTAMP,
    entregada_en TIMESTAMP,
    devuelta_en TIMESTAMP,
    CONSTRAINT chk_periodo_valido CHECK (inicio < fin)
);

CREATE TABLE historial_estados (
    id UUID PRIMARY KEY,
    solicitud_id UUID NOT NULL REFERENCES solicitudes_prestamo(id),
    estado_anterior VARCHAR(30),
    estado_nuevo VARCHAR(30) NOT NULL,
    actor_username VARCHAR(80) NOT NULL,
    fecha_hora TIMESTAMP NOT NULL,
    observacion TEXT
);

CREATE INDEX idx_solicitudes_unidad_id ON solicitudes_prestamo(unidad_id);
CREATE INDEX idx_solicitudes_solicitante ON solicitudes_prestamo(solicitante_username);
CREATE INDEX idx_solicitudes_estado ON solicitudes_prestamo(estado);
CREATE INDEX idx_historial_solicitud_id ON historial_estados(solicitud_id);
