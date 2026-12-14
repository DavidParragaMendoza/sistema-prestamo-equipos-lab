package com.lab.prestamo_equipos_backend.adapters.out.persistence;

import com.lab.prestamo_equipos_backend.application.GestionEquiposService;
import com.lab.prestamo_equipos_backend.application.GestionSolicitudesService;
import com.lab.prestamo_equipos_backend.ports.in.GestionEquiposUseCase;
import com.lab.prestamo_equipos_backend.ports.in.GestionSolicitudesUseCase;
import com.lab.prestamo_equipos_backend.ports.out.EquipoUnidadRepositoryPort;
import com.lab.prestamo_equipos_backend.ports.out.RelojPort;
import com.lab.prestamo_equipos_backend.ports.out.SolicitudPrestamoRepositoryPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationBeansConfig {

    @Bean
    public GestionEquiposUseCase gestionEquiposUseCase(
            EquipoUnidadRepositoryPort equipoRepo,
            SolicitudPrestamoRepositoryPort solicitudRepo
    ) {
        return new GestionEquiposService(equipoRepo, solicitudRepo);
    }

    @Bean
    public GestionSolicitudesUseCase gestionSolicitudesUseCase(
            EquipoUnidadRepositoryPort equipoRepo,
            SolicitudPrestamoRepositoryPort solicitudRepo,
            RelojPort reloj
    ) {
        return new GestionSolicitudesService(equipoRepo, solicitudRepo, reloj);
    }
}
