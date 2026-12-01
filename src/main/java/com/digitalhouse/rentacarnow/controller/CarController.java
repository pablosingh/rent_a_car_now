package com.digitalhouse.rentacarnow.controller;

import com.digitalhouse.rentacarnow.dto.ApiResponse;
import com.digitalhouse.rentacarnow.dto.AvailabilitySlot;
import com.digitalhouse.rentacarnow.dto.CarRequest;
import com.digitalhouse.rentacarnow.dto.CarUpdateRequest;
import com.digitalhouse.rentacarnow.dto.OwnerContactResponse;
import com.digitalhouse.rentacarnow.dto.PageResponse;
import com.digitalhouse.rentacarnow.entity.Car;
import com.digitalhouse.rentacarnow.security.CurrentUserService;
import com.digitalhouse.rentacarnow.service.CarService;
import com.digitalhouse.rentacarnow.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import jakarta.validation.Valid;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Tag(name = "Autos", description = "Catálogo de autos: búsqueda pública y gestión (crear, editar, borrar, imágenes).")
@RestController
@RequestMapping("/api/cars")
public class CarController {
    private final CarService carService;
    private final ReservationService reservationService;
    private final CurrentUserService currentUserService;

    public CarController(CarService carService, ReservationService reservationService, CurrentUserService currentUserService) {
        this.carService = carService;
        this.reservationService = reservationService;
        this.currentUserService = currentUserService;
    }

    @Operation(summary = "Listar autos (paginado)",
            description = "Devuelve autos paginados. Los filtros se resuelven en el backend.")
    @GetMapping
    public ApiResponse<PageResponse<Car>> findAll(
            @Parameter(description = "Solo autos disponibles para reservar") @RequestParam(required = false) Boolean available,
            @Parameter(description = "Nombre exacto de la categoría", example = "SUV") @RequestParam(required = false) String category,
            @Parameter(description = "Filtra por dueño") @RequestParam(required = false) Long ownerId,
            @Parameter(description = "Búsqueda por marca/modelo/categoría/feature (sin acentos en categoría/feature)", example = "toyota") @RequestParam(required = false) String q,
            @Parameter(description = "Nombre de la feature", example = "Aire acondicionado") @RequestParam(required = false) String feature,
            @Parameter(description = "Inicio del rango de disponibilidad (ISO-8601)") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @Parameter(description = "Fin del rango de disponibilidad (ISO-8601)") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
            @PageableDefault(size = 10) Pageable pageable) {
        Page<Car> page = ownerId != null
                ? carService.findByOwner(ownerId, pageable)
                : carService.findAll(available, category, q, feature, from, to, pageable);
        return ApiResponse.success(PageResponse.from(page));
    }

    @Operation(summary = "Autos aleatorios",
            description = "Devuelve hasta `limit` autos al azar (máximo 50).")
    @GetMapping("/random")
    public ApiResponse<List<Car>> findRandom(
            @Parameter(description = "Cantidad de autos (máx 50)", example = "10") @RequestParam(required = false) Integer limit,
            @Parameter(description = "Solo autos disponibles") @RequestParam(required = false) Boolean available,
            @Parameter(description = "Nombre exacto de la categoría", example = "SUV") @RequestParam(required = false) String category,
            @Parameter(description = "Búsqueda por marca/modelo/categoría/feature", example = "electric") @RequestParam(required = false) String q,
            @Parameter(description = "Nombre de la feature", example = "Bluetooth") @RequestParam(required = false) String feature,
            @Parameter(description = "Inicio del rango de disponibilidad (ISO-8601)") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @Parameter(description = "Fin del rango de disponibilidad (ISO-8601)") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to) {
        return ApiResponse.success(carService.findRandom(limit, available, category, q, feature, from, to));
    }

    @Operation(summary = "Detalle de un auto por patente")
    @GetMapping("/{plate}")
    public ApiResponse<Car> findByPlate(@Parameter(description = "Patente del auto", example = "AB123CD") @PathVariable String plate) {
        return ApiResponse.success(carService.findByPlate(plate));
    }

    @Operation(summary = "Disponibilidad de un auto",
            description = "Rangos reservados (sin datos personales) de un auto, opcionalmente acotados por `from`/`to`.")
    @GetMapping("/{carId}/availability")
    public ApiResponse<List<AvailabilitySlot>> availability(
            @Parameter(description = "Id del auto") @PathVariable Long carId,
            @Parameter(description = "Inicio del rango (ISO-8601)") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @Parameter(description = "Fin del rango (ISO-8601)") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to) {
        return ApiResponse.success(reservationService.findAvailability(carId, from, to));
    }

    @Operation(summary = "Contacto WhatsApp del dueño",
            description = "Requiere sesión y tener una reserva del auto (o ser staff del auto / ADMIN). HTTP 403 sin reserva, 404 si el dueño no registró teléfono.")
    @SecurityRequirement(name = "bearerAuth")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin reserva del auto")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "El dueño no registró teléfono")
    @GetMapping("/{carId}/contact")
    public ApiResponse<OwnerContactResponse> contact(@Parameter(description = "Id del auto") @PathVariable Long carId) {
        return ApiResponse.success(reservationService.getContactByCar(carId, currentUserService.currentUser()));
    }

    @Operation(summary = "Crear un auto",
            description = "OWNER crea para sí mismo, EMPLOYEE para el owner de su cuenta y ADMIN debe indicar `ownerId`.")
    @SecurityRequirement(name = "bearerAuth")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos inválidos")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Categoría o features inexistentes")
    @PostMapping
    public ApiResponse<Car> createCar(@Valid @RequestBody CarRequest request,
                                      @Parameter(description = "Id del dueño (obligatorio solo para ADMIN)") @RequestParam(required = false) Long ownerId) {
        Set<Long> featureIds = request.features() != null
                ? request.features().stream().map(f -> f.id()).collect(Collectors.toSet())
                : Set.of();
        Long categoryId = request.category() != null ? request.category().id() : null;
        return ApiResponse.success(carService.createCar(request.plate(), request.brand(), request.model(),
                request.year(), request.pricePerDay(), request.pricePerHour(), request.available(), categoryId,
                featureIds, ownerId, currentUserService.currentUser()));
    }

    @Operation(summary = "Borrar un auto por id")
    @SecurityRequirement(name = "bearerAuth")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permiso")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Auto inexistente")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteCarById(@Parameter(description = "Id del auto") @PathVariable Long id) {
        carService.deleteCarById(id, currentUserService.currentUser());
        return ApiResponse.success(null);
    }

    @Operation(summary = "Actualizar un auto por patente")
    @SecurityRequirement(name = "bearerAuth")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos inválidos")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permiso")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Auto inexistente")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Categoría o features inexistentes")
    @PutMapping("/{plate}")
    public ApiResponse<Car> updateCar(@Parameter(description = "Patente del auto", example = "AB123CD") @PathVariable String plate,
                                      @Valid @RequestBody CarUpdateRequest request) {
        Set<Long> featureIds = request.features() != null
                ? request.features().stream().map(f -> f.id()).collect(Collectors.toSet())
                : Set.of();
        Long categoryId = request.category() != null ? request.category().id() : null;
        return ApiResponse.success(carService.updateCar(plate, request.brand(), request.model(),
                request.year(), request.pricePerDay(), request.pricePerHour(), request.available(),
                categoryId, featureIds, currentUserService.currentUser()));
    }

    @Operation(summary = "Subir una imagen del auto", description = "multipart/form-data con el campo `file`.")
    @SecurityRequirement(name = "bearerAuth")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Auto inexistente")
    @PostMapping("/{plate}/images")
    public ApiResponse<Car> uploadImage(@Parameter(description = "Patente del auto", example = "AB123CD") @PathVariable String plate,
                                        @Parameter(description = "Archivo de imagen") @RequestParam("file") MultipartFile file) {
        return ApiResponse.success(carService.uploadImage(plate, file, currentUserService.currentUser()));
    }

    @Operation(summary = "Borrar una imagen del auto")
    @SecurityRequirement(name = "bearerAuth")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Auto o imagen inexistente")
    @DeleteMapping("/{plate}/images")
    public ApiResponse<Car> deleteImage(@Parameter(description = "Patente del auto", example = "AB123CD") @PathVariable String plate,
                                        @Parameter(description = "Path de la imagen a borrar", example = "/uploads/abc.jpg") @RequestParam String imagePath) {
        carService.deleteImage(plate, imagePath, currentUserService.currentUser());
        return ApiResponse.success(carService.findByPlate(plate));
    }
}
