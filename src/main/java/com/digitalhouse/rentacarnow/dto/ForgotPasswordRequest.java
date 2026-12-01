package com.digitalhouse.rentacarnow.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Solicitud de recupero de contraseña.")
public record ForgotPasswordRequest(
        @Schema(description = "Email de la cuenta", example = "user@rentacarnow.com") @NotBlank @Email String email
) {}
