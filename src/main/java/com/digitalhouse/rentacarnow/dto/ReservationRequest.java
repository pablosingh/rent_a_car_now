package com.digitalhouse.rentacarnow.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

@Schema(description = "Datos para crear o actualizar una reserva.")
public record ReservationRequest(
        @Schema(description = "Inicio (ISO-8601, cada 30 min)", example = "2026-12-10T09:00:00Z")
        @NotNull(message = "startAt es obligatorio") Instant startAt,
        @Schema(description = "Fin (ISO-8601, cada 30 min)", example = "2026-12-10T18:00:00Z")
        @NotNull(message = "endAt es obligatorio") Instant endAt,
        @Schema(description = "Id del auto", example = "1")
        @NotNull(message = "carId es obligatorio") Long carId,
        @Schema(description = "Id del usuario que reserva", example = "4")
        @NotNull(message = "userId es obligatorio") Long userId
) {}
