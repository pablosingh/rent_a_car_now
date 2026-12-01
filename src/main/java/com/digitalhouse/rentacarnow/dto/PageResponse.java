package com.digitalhouse.rentacarnow.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.domain.Page;

import java.util.List;

@Schema(description = "Página de resultados.")
public record PageResponse<T>(
        @Schema(description = "Contenido de la página") List<T> content,
        @Schema(description = "Cantidad total de elementos", example = "128") long totalElements,
        @Schema(description = "Cantidad total de páginas", example = "13") int totalPages,
        @Schema(description = "Número de página actual (0-indexado)", example = "0") int page,
        @Schema(description = "Tamaño de página", example = "10") int size,
        @Schema(description = "Indica si hay página siguiente", example = "true") boolean hasNext
) {
    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(
                page.getContent(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.getNumber(),
                page.getSize(),
                page.hasNext()
        );
    }
}
