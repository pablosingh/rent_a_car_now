package com.digitalhouse.rentacarnow.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Credenciales de login.")
public record LoginRequest(
        @Schema(description = "Email", example = "user@rentacarnow.com") String email,
        @Schema(description = "Contraseña", example = "User123!") String password
) {}
