package com.digitalhouse.rentacarnow.controller;

import com.digitalhouse.rentacarnow.dto.ApiResponse;
import com.digitalhouse.rentacarnow.entity.Favorite;
import com.digitalhouse.rentacarnow.security.CurrentUserService;
import com.digitalhouse.rentacarnow.service.FavoriteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "Favoritos", description = "Autos favoritos del usuario autenticado.")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {
    private final FavoriteService favoriteService;
    private final CurrentUserService currentUserService;

    public FavoriteController(FavoriteService favoriteService, CurrentUserService currentUserService) {
        this.favoriteService = favoriteService;
        this.currentUserService = currentUserService;
    }

    @Operation(summary = "Agregar un auto a favoritos")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Auto inexistente")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "El auto ya está en favoritos")
    @PostMapping("/{carId}")
    public ApiResponse<Favorite> add(@Parameter(description = "Id del auto") @PathVariable Long carId) {
        return ApiResponse.success(favoriteService.add(carId, currentUserService.currentUser()));
    }

    @Operation(summary = "Quitar un auto de favoritos")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No estaba en favoritos")
    @DeleteMapping("/{carId}")
    public ApiResponse<Void> remove(@Parameter(description = "Id del auto") @PathVariable Long carId) {
        favoriteService.remove(carId, currentUserService.currentUser());
        return ApiResponse.success(null);
    }

    @Operation(summary = "Listar mis favoritos")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @GetMapping
    public ApiResponse<List<Favorite>> listMy() {
        return ApiResponse.success(favoriteService.listMy(currentUserService.currentUser()));
    }

    @Operation(summary = "Chequear si un auto es favorito", description = "Devuelve `{ favorite: true|false }`.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @GetMapping("/{carId}/check")
    public ApiResponse<Map<String, Boolean>> check(@Parameter(description = "Id del auto") @PathVariable Long carId) {
        boolean fav = favoriteService.isFavorite(carId, currentUserService.currentUser());
        return ApiResponse.success(Map.of("favorite", fav));
    }
}
