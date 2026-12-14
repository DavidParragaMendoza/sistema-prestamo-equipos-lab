package com.lab.prestamo_equipos_backend.adapters.in.web.dto;

import jakarta.validation.constraints.NotBlank;

public final class AuthDtos {

    private AuthDtos() {
    }

    public record LoginRequest(
            @NotBlank(message = "El usuario es obligatorio") String username,
            @NotBlank(message = "La contrasena es obligatoria") String password
    ) {
    }

    public record AuthUserResponse(String username, String rol) {
    }

    public record CsrfTokenResponse(String headerName, String parameterName, String token) {
    }

    public record LogoutResponse(String message) {
    }
}
