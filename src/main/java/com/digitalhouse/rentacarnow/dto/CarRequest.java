package com.digitalhouse.rentacarnow.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

@Schema(description = "Datos para crear un auto.")
public record CarRequest(
        @Schema(description = "Patente (6-10 caracteres)", example = "AB123CD")
        @NotBlank(message = "La patente es obligatoria.")
        @Size(min = 6, max = 10, message = "La patente debe tener entre 6 y 10 caracteres.")
        String plate,
        @Schema(description = "Marca", example = "Toyota")
        @NotBlank(message = "La marca es obligatoria.")
        @Size(max = 100, message = "La marca no puede superar los 100 caracteres.")
        String brand,
        @Schema(description = "Modelo", example = "Corolla")
        @NotBlank(message = "El modelo es obligatorio.")
        @Size(max = 100, message = "El modelo no puede superar los 100 caracteres.")
        String model,
        @Schema(description = "Año (2010-2026)", example = "2022")
        @NotNull(message = "El año es obligatorio.")
        @Min(value = 2010, message = "El año no puede ser anterior a 2010.")
        @Max(value = 2026, message = "El año no puede ser posterior a 2026.")
        Integer year,
        @Schema(description = "Precio por día", example = "35000.00")
        @NotNull(message = "El precio por día es obligatorio.")
        @DecimalMin(value = "0.01", message = "El precio por día debe ser mayor a 0.")
        Double pricePerDay,
        @Schema(description = "Precio por hora", example = "4500.00")
        @NotNull(message = "El precio por hora es obligatorio.")
        @DecimalMin(value = "0.01", message = "El precio por hora debe ser mayor a 0.")
        Double pricePerHour,
        @Schema(description = "Disponible para reservas", example = "true")
        @NotNull(message = "El campo disponible es obligatorio.")
        Boolean available,
        @Schema(description = "Categoría del auto")
        @NotNull(message = "La categoría es obligatoria.")
        @Valid
        CategoryRef category,
        @Schema(description = "Features del auto (ids existentes)")
        @Valid
        List<FeatureRef> features
) {
    @Schema(description = "Referencia a una categoría existente.")
    public record CategoryRef(
            @Schema(description = "Id de la categoría", example = "4")
            @NotNull(message = "El id de la categoría es obligatorio.")
            Long id
    ) {
    }

    @Schema(description = "Referencia a una feature existente.")
    public record FeatureRef(
            @Schema(description = "Id de la feature", example = "1")
            @NotNull(message = "El id de la feature es obligatorio.")
            Long id
    ) {
    }
}
