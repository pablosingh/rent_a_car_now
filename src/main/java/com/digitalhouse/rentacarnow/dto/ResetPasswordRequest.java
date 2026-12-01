package com.digitalhouse.rentacarnow.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Restablecimiento de contraseña con token.")
public record ResetPasswordRequest(
        @Schema(description = "Token recibido por mail") @NotBlank String token,
        @Schema(description = "Nueva contraseña (8-100 caracteres)", example = "NuevaClave123!") @NotBlank @Size(min = 8, max = 100) String password
) {}
