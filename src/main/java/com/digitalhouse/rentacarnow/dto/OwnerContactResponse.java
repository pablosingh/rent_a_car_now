package com.digitalhouse.rentacarnow.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos de contacto WhatsApp del dueño de un auto.")
public record OwnerContactResponse(
        @Schema(description = "Nombre completo del dueño", example = "Juan Pérez") String ownerName,
        @Schema(description = "Teléfono WhatsApp", example = "+5491155556666") String phone,
        @Schema(description = "Link wa.me con mensaje pre-armado", example = "https://wa.me/5491155556666?text=...") String waLink
) {
}
