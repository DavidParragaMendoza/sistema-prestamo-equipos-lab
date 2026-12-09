package com.lab.prestamo_equipos_backend;

import org.springframework.boot.SpringApplication;

public class TestPrestamoEquiposBackendApplication {

	public static void main(String[] args) {
		SpringApplication.from(PrestamoEquiposBackendApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
