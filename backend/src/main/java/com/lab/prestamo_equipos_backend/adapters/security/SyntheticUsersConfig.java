package com.lab.prestamo_equipos_backend.adapters.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

@Configuration
public class SyntheticUsersConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(
            PasswordEncoder passwordEncoder,
            @Value("${app.demo.solicitante1.password:demo-solicitante-1}") String solicitante1Pass,
            @Value("${app.demo.solicitante2.password:demo-solicitante-2}") String solicitante2Pass,
            @Value("${app.demo.laboratorista1.password:demo-laboratorista-1}") String laboratorista1Pass
    ) {
        var solicitante1 = User.builder()
                .username("solicitante1")
                .password(passwordEncoder.encode(solicitante1Pass))
                .roles("SOLICITANTE")
                .build();

        var solicitante2 = User.builder()
                .username("solicitante2")
                .password(passwordEncoder.encode(solicitante2Pass))
                .roles("SOLICITANTE")
                .build();

        var laboratorista1 = User.builder()
                .username("laboratorista1")
                .password(passwordEncoder.encode(laboratorista1Pass))
                .roles("LABORATORISTA")
                .build();

        return new InMemoryUserDetailsManager(solicitante1, solicitante2, laboratorista1);
    }
}
