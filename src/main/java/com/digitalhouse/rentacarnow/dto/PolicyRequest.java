package com.digitalhouse.rentacarnow.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Datos de una política de la empresa.")
public record PolicyRequest(
        @Schema(description = "Título único", example = "Reservas y Tarifas") @NotBlank String title,
        @Schema(description = "Slug único para anclas", example = "reservas-tarifas") @NotBlank String slug,
        @Schema(description = "Contenido en texto", example = "Texto de la política...") @NotBlank String content,
        @Schema(description = "Orden de visualización", example = "1") @NotNull Integer displayOrder
) {
}
