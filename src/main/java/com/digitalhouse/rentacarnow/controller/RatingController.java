package com.digitalhouse.rentacarnow.controller;

import com.digitalhouse.rentacarnow.dto.ApiResponse;
import com.digitalhouse.rentacarnow.dto.RatingRequest;
import com.digitalhouse.rentacarnow.entity.Rating;
import com.digitalhouse.rentacarnow.security.CurrentUserService;
import com.digitalhouse.rentacarnow.service.RatingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "Valoraciones", description = "Puntuaciones de 5 estrellas por auto y por reserva COMPLETED.")
@RestController
@RequestMapping("/api/ratings")
public class RatingController {

    private final RatingService ratingService;
    private final CurrentUserService currentUserService;

    public RatingController(RatingService ratingService, CurrentUserService currentUserService) {
        this.ratingService = ratingService;
        this.currentUserService = currentUserService;
    }

    @Operation(summary = "Puntuar una reserva",
            description = "Solo el dueño de la reserva (o ADMIN) y solo si la reserva está COMPLETED. Una puntuación por reserva.")
    @SecurityRequirement(name = "bearerAuth")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos inválidos")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "No es dueño de la reserva")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "La reserva no está COMPLETED o ya tiene puntuación")
    @PostMapping
    public ApiResponse<Rating> create(@Valid @RequestBody RatingRequest request) {
        return ApiResponse.success(ratingService.create(request, currentUserService.currentUser()));
    }

    @Operation(summary = "Actualizar una puntuación",
            description = "Body `{ score, comment }`. Solo dueño o ADMIN.")
    @SecurityRequirement(name = "bearerAuth")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permiso")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Score fuera de rango")
    @PutMapping("/{id}")
    public ApiResponse<Rating> update(@Parameter(description = "Id de la puntuación") @PathVariable Long id,
                                      @RequestBody Map<String, Object> body) {
        Integer score = body.get("score") != null ? Integer.valueOf(body.get("score").toString()) : null;
        String comment = body.get("comment") != null ? body.get("comment").toString() : null;
        return ApiResponse.success(ratingService.update(id, score, comment, currentUserService.currentUser()));
    }

    @Operation(summary = "Borrar una puntuación", description = "Solo dueño o ADMIN.")
    @SecurityRequirement(name = "bearerAuth")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permiso")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Puntuación inexistente")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@Parameter(description = "Id de la puntuación") @PathVariable Long id) {
        ratingService.delete(id, currentUserService.currentUser());
        return ApiResponse.success(null);
    }

    @Operation(summary = "Puntuaciones de un auto (público)")
    @GetMapping("/car/{carId}")
    public ApiResponse<List<Rating>> findByCar(@Parameter(description = "Id del auto") @PathVariable Long carId) {
        return ApiResponse.success(ratingService.findByCar(carId));
    }

    @Operation(summary = "Promedio de puntuaciones de un auto (público)",
            description = "Devuelve `{ average, count }`. average con 1 decimal; 0.0/0 si no hay puntuaciones.")
    @GetMapping("/car/{carId}/average")
    public ApiResponse<Map<String, Object>> averageByCar(@Parameter(description = "Id del auto") @PathVariable Long carId) {
        return ApiResponse.success(ratingService.averageByCar(carId));
    }

    @Operation(summary = "Mis puntuaciones")
    @SecurityRequirement(name = "bearerAuth")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @GetMapping("/my")
    public ApiResponse<List<Rating>> findMy() {
        return ApiResponse.success(ratingService.findMy(currentUserService.currentUser()));
    }

    @Operation(summary = "Puntuación de una reserva", description = "Dueño de la reserva o staff del auto.")
    @SecurityRequirement(name = "bearerAuth")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permiso sobre la reserva")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Sin puntuación para la reserva")
    @GetMapping("/reservation/{reservationId}")
    public ApiResponse<Rating> findByReservation(@Parameter(description = "Id de la reserva") @PathVariable Long reservationId) {
        return ApiResponse.success(ratingService.findByReservation(reservationId, currentUserService.currentUser()));
    }
}
