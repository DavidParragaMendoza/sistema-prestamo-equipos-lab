package com.lab.prestamo_equipos_backend.adapters.in.web;

import com.lab.prestamo_equipos_backend.ports.out.HealthCheckPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/health")
public class HealthController {

    private final HealthCheckPort healthCheckPort;

    public HealthController(HealthCheckPort healthCheckPort) {
        this.healthCheckPort = healthCheckPort;
    }

    @GetMapping
    public ResponseEntity<Map<String, String>> health() {
        boolean dbUp = healthCheckPort.baseDeDatosDisponible();
        if (!dbUp) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("status", "DOWN", "database", "DOWN"));
        }
        return ResponseEntity.ok(Map.of("status", "UP", "database", "UP"));
    }
}
