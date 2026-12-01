package com.digitalhouse.rentacarnow.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Datos para puntuar una reserva completada.")
public record RatingRequest(
        @Schema(description = "Id de la reserva (debe estar COMPLETED)", example = "10")
        @NotNull Long reservationId,
        @Schema(description = "Puntaje de 1 a 5", example = "5")
        @NotNull @Min(1) @Max(5) Integer score,
        @Schema(description = "Comentario opcional", example = "Excelente auto y atención.") String comment
) {
}
