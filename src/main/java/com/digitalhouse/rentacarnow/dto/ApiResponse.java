package com.digitalhouse.rentacarnow.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Envoltura estándar de las respuestas de la API.")
public record ApiResponse<T>(
        @Schema(description = "Código HTTP", example = "200") int status,
        @Schema(description = "Mensaje descriptivo", example = "Success") String message,
        @Schema(description = "Datos de la respuesta") T data
) {
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(200, "Success", data);
    }

    public static <T> ApiResponse<T> error(int status, String message) {
        return new ApiResponse<>(status, message, null);
    }
}
