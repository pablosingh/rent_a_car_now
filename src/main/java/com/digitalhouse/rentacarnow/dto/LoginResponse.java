package com.digitalhouse.rentacarnow.dto;

import com.digitalhouse.rentacarnow.entity.User;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Respuesta del login: JWT y usuario autenticado.")
public record LoginResponse(
        @Schema(description = "JWT a usar en el header Authorization: Bearer <token>") String token,
        @Schema(description = "Usuario autenticado (sin contraseña)") User user
) {}
