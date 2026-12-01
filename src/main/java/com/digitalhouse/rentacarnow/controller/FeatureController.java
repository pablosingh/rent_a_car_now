package com.digitalhouse.rentacarnow.controller;

import com.digitalhouse.rentacarnow.dto.ApiResponse;
import com.digitalhouse.rentacarnow.entity.Feature;
import com.digitalhouse.rentacarnow.service.FeatureService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Features", description = "Características de autos. Lectura pública; CRUD solo ADMIN (CATALOG_MANAGE).")
@RestController
@RequestMapping("/api/features")
public class FeatureController {
    private final FeatureService featureService;

    public FeatureController(FeatureService featureService) {
        this.featureService = featureService;
    }

    @Operation(summary = "Listar features (público)")
    @GetMapping
    public ApiResponse<List<Feature>> findAll() {
        return ApiResponse.success(featureService.findAll());
    }

    @Operation(summary = "Crear una feature", description = "Solo ADMIN (CATALOG_MANAGE).")
    @SecurityRequirement(name = "bearerAuth")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permiso CATALOG_MANAGE")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "La feature ya existe")
    @PostMapping
    public ApiResponse<Feature> create(@Parameter(description = "Nombre de la feature", example = "Bluetooth") @RequestParam String name,
                                       @Parameter(description = "Ícono de react-icons", example = "FaBluetooth") @RequestParam(value = "icon", required = false) String icon) {
        return ApiResponse.success(featureService.create(name, icon));
    }

    @Operation(summary = "Actualizar una feature", description = "Solo ADMIN (CATALOG_MANAGE).")
    @SecurityRequirement(name = "bearerAuth")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Nombre en blanco")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permiso CATALOG_MANAGE")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Feature inexistente")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Nombre duplicado")
    @PutMapping("/{id}")
    public ApiResponse<Feature> update(@Parameter(description = "Id de la feature") @PathVariable Long id,
                                       @Parameter(description = "Nombre de la feature", example = "Bluetooth") @RequestParam String name,
                                       @Parameter(description = "Ícono de react-icons", example = "FaBluetooth") @RequestParam(value = "icon", required = false) String icon) {
        return ApiResponse.success(featureService.update(id, name, icon));
    }

    @Operation(summary = "Borrar una feature", description = "Solo ADMIN (CATALOG_MANAGE).")
    @SecurityRequirement(name = "bearerAuth")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permiso CATALOG_MANAGE")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Feature inexistente")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@Parameter(description = "Id de la feature") @PathVariable Long id) {
        featureService.delete(id);
        return ApiResponse.success(null);
    }
}
