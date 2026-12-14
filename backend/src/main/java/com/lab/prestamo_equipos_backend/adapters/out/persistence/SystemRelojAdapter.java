package com.lab.prestamo_equipos_backend.adapters.out.persistence;

import com.lab.prestamo_equipos_backend.ports.out.RelojPort;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class SystemRelojAdapter implements RelojPort {

    @Override
    public LocalDateTime ahora() {
        return LocalDateTime.now();
    }
}
