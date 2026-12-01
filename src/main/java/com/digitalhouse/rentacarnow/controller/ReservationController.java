package com.digitalhouse.rentacarnow.controller;

import com.digitalhouse.rentacarnow.dto.ApiResponse;
import com.digitalhouse.rentacarnow.dto.OwnerContactResponse;
import com.digitalhouse.rentacarnow.dto.PageResponse;
import com.digitalhouse.rentacarnow.dto.ReservationRequest;
import com.digitalhouse.rentacarnow.entity.Reservation;
import com.digitalhouse.rentacarnow.entity.ReservationStatus;
import com.digitalhouse.rentacarnow.security.CurrentUserService;
import com.digitalhouse.rentacarnow.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@Tag(name = "Reservas", description = "Reservas de autos: creación, historial, despacho/completado/cancelación y contacto con el dueño.")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/reservations")
public class ReservationController {
    private final ReservationService reservationService;
    private final CurrentUserService currentUserService;

    public ReservationController(ReservationService reservationService, CurrentUserService currentUserService) {
        this.reservationService = reservationService;
        this.currentUserService = currentUserService;
    }

    @Operation(summary = "Listar reservas",
            description = "Scope por rol: ADMIN todas, OWNER las de sus autos, EMPLOYEE las del owner de su cuenta, USER las propias.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @GetMapping
    public ApiResponse<List<Reservation>> findAll() {
        return ApiResponse.success(reservationService.findAll(currentUserService.currentUser()));
    }

    @Operation(summary = "Mis reservas")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @GetMapping("/my")
    public ApiResponse<List<Reservation>> findMy() {
        return ApiResponse.success(reservationService.findMy(currentUserService.currentUser()));
    }

    @Operation(summary = "Historial paginado de reservas",
            description = "USER solo puede consultar su propio historial; ADMIN puede consultar cualquier `userId`.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "USER consultando otro usuario")
    @GetMapping("/history")
    public ApiResponse<PageResponse<Reservation>> history(
            @Parameter(description = "Id de usuario (default: el autenticado; ADMIN puede indicar otro)") @RequestParam(required = false) Long userId,
            @Parameter(description = "Estado de la reserva") @RequestParam(required = false) ReservationStatus status,
            @Parameter(description = "Desde (ISO-8601), filtra por startAt") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @Parameter(description = "Hasta (ISO-8601), filtra por startAt") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
            @PageableDefault(size = 10, sort = "startAt", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<Reservation> page = reservationService.findHistory(userId, status, from, to, pageable, currentUserService.currentUser());
        return ApiResponse.success(PageResponse.from(page));
    }

    @Operation(summary = "Detalle de una reserva")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permiso sobre la reserva")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Reserva inexistente")
    @GetMapping("/{id}")
    public ApiResponse<Reservation> findById(@Parameter(description = "Id de la reserva") @PathVariable Long id) {
        return ApiResponse.success(reservationService.findById(id, currentUserService.currentUser()));
    }

    @Operation(summary = "Contacto WhatsApp del dueño por reserva",
            description = "Solo el dueño de la reserva, el staff del auto o ADMIN. HTTP 404 si el dueño no registró teléfono.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permiso sobre la reserva")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Reserva inexistente o dueño sin teléfono")
    @GetMapping("/{id}/contact")
    public ApiResponse<OwnerContactResponse> contact(@Parameter(description = "Id de la reserva") @PathVariable Long id) {
        return ApiResponse.success(reservationService.getContactByReservation(id, currentUserService.currentUser()));
    }

    @Operation(summary = "Crear una reserva",
            description = "Nace en estado PENDING. Valida disponibilidad, rango de media hora, duración mínima 1h, buffer de limpieza 1h y descuento 10% si supera 48h.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos inválidos")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "USER reservando para otro usuario")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Solape, auto no disponible o fecha/hora inválida")
    @PostMapping
    public ApiResponse<Reservation> createReservation(@Valid @RequestBody ReservationRequest request) {
        return ApiResponse.success(reservationService.createReservation(
                request.startAt(), request.endAt(), request.carId(), request.userId(), currentUserService.currentUser()));
    }

    @Operation(summary = "Borrar una reserva")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permiso sobre la reserva")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Reserva inexistente")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteReservationById(@Parameter(description = "Id de la reserva") @PathVariable Long id) {
        reservationService.deleteReservationById(id, currentUserService.currentUser());
        return ApiResponse.success(null);
    }

    @Operation(summary = "Actualizar una reserva",
            description = "Mismas validaciones que la creación, excluyendo la propia reserva del chequeo de solape.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos inválidos")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permiso sobre la reserva")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Reserva inexistente")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Solape, auto no disponible o fecha/hora inválida")
    @PutMapping("/{id}")
    public ApiResponse<Reservation> updateReservation(@Parameter(description = "Id de la reserva") @PathVariable Long id,
                                                      @Valid @RequestBody ReservationRequest request) {
        return ApiResponse.success(reservationService.updateReservation(
                id, request.startAt(), request.endAt(), request.carId(), request.userId(), currentUserService.currentUser()));
    }

    @Operation(summary = "Despachar una reserva", description = "PENDING -> DISPATCHED. Solo OWNER/EMPLOYEE/ADMIN con permiso.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "No es staff")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "La reserva no está PENDING")
    @PostMapping("/{id}/dispatch")
    public ApiResponse<Reservation> dispatch(@Parameter(description = "Id de la reserva") @PathVariable Long id) {
        return ApiResponse.success(reservationService.dispatchReservation(id, currentUserService.currentUser()));
    }

    @Operation(summary = "Completar una reserva", description = "DISPATCHED -> COMPLETED. Solo staff.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "No es staff")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "La reserva no está DISPATCHED")
    @PostMapping("/{id}/complete")
    public ApiResponse<Reservation> complete(@Parameter(description = "Id de la reserva") @PathVariable Long id) {
        return ApiResponse.success(reservationService.completeReservation(id, currentUserService.currentUser()));
    }

    @Operation(summary = "Cancelar una reserva",
            description = "Staff puede cancelar PENDING; USER solo sus propias PENDING. No aplica a COMPLETED/CANCELLED.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permiso sobre la reserva")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Estado no cancelable")
    @PostMapping("/{id}/cancel")
    public ApiResponse<Reservation> cancel(@Parameter(description = "Id de la reserva") @PathVariable Long id) {
        return ApiResponse.success(reservationService.cancelReservation(id, currentUserService.currentUser()));
    }

    @Operation(summary = "Revertir una reserva",
            description = "Solo staff: DISPATCHED->PENDING, COMPLETED->DISPATCHED, CANCELLED->PENDING.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "No es staff")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Transición no permitida")
    @PostMapping("/{id}/revert")
    public ApiResponse<Reservation> revert(@Parameter(description = "Id de la reserva") @PathVariable Long id) {
        return ApiResponse.success(reservationService.revertReservation(id, currentUserService.currentUser()));
    }
}
