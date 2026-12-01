package com.digitalhouse.rentacarnow.dto;

import com.digitalhouse.rentacarnow.entity.ReservationStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Slot de disponibilidad de un auto (sin datos personales).")
public record AvailabilitySlot(
        @Schema(description = "Inicio del rango reservado", example = "2026-12-10T09:00:00Z") Instant startAt,
        @Schema(description = "Fin del rango reservado", example = "2026-12-10T18:00:00Z") Instant endAt,
        @Schema(description = "Estado de la reserva que ocupa el rango") ReservationStatus status
) {
    public static AvailabilitySlot from(com.digitalhouse.rentacarnow.entity.Reservation r) {
        return new AvailabilitySlot(r.getStartAt(), r.getEndAt(), r.getStatus());
    }
}
