package com.lab.prestamo_equipos_backend.adapters.out.persistence;

import com.lab.prestamo_equipos_backend.ports.out.HealthCheckPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class PostgresHealthCheckAdapter implements HealthCheckPort {

    private final JdbcTemplate jdbcTemplate;

    public PostgresHealthCheckAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public boolean baseDeDatosDisponible() {
        try {
            Integer result = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            return result != null && result == 1;
        } catch (Exception ex) {
            return false;
        }
    }
}
