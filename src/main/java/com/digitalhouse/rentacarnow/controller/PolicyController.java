package com.digitalhouse.rentacarnow.controller;

import com.digitalhouse.rentacarnow.dto.ApiResponse;
import com.digitalhouse.rentacarnow.dto.PolicyRequest;
import com.digitalhouse.rentacarnow.entity.Policy;
import com.digitalhouse.rentacarnow.service.PolicyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Políticas", description = "Políticas de la empresa. Lectura pública; CRUD solo ADMIN (POLICY_MANAGE).")
@RestController
@RequestMapping("/api/policies")
public class PolicyController {
    private final PolicyService policyService;

    public PolicyController(PolicyService policyService) {
        this.policyService = policyService;
    }

    @Operation(summary = "Listar políticas (público)", description = "Ordenadas por `displayOrder`.")
    @GetMapping
    public ApiResponse<List<Policy>> findAll() {
        return ApiResponse.success(policyService.findAll());
    }

    @Operation(summary = "Política por id (público)")
    @GetMapping("/{id}")
    public ApiResponse<Policy> findById(@Parameter(description = "Id de la política") @PathVariable Long id) {
        return ApiResponse.success(policyService.findById(id));
    }

    @Operation(summary = "Política por slug (público)", example = "reservas-tarifas")
    @GetMapping("/slug/{slug}")
    public ApiResponse<Policy> findBySlug(@Parameter(description = "Slug de la política", example = "reservas-tarifas") @PathVariable String slug) {
        return ApiResponse.success(policyService.findBySlug(slug));
    }

    @Operation(summary = "Crear una política", description = "Solo ADMIN (POLICY_MANAGE).")
    @SecurityRequirement(name = "bearerAuth")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos inválidos")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permiso POLICY_MANAGE")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Title o slug duplicado")
    @PostMapping
    public ApiResponse<Policy> create(@Valid @RequestBody PolicyRequest request) {
        return ApiResponse.success(policyService.create(request));
    }

    @Operation(summary = "Actualizar una política", description = "Solo ADMIN (POLICY_MANAGE).")
    @SecurityRequirement(name = "bearerAuth")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos inválidos")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permiso POLICY_MANAGE")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Política inexistente")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Title o slug duplicado")
    @PutMapping("/{id}")
    public ApiResponse<Policy> update(@Parameter(description = "Id de la política") @PathVariable Long id,
                                     @Valid @RequestBody PolicyRequest request) {
        return ApiResponse.success(policyService.update(id, request));
    }

    @Operation(summary = "Borrar una política", description = "Solo ADMIN (POLICY_MANAGE).")
    @SecurityRequirement(name = "bearerAuth")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permiso POLICY_MANAGE")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Política inexistente")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@Parameter(description = "Id de la política") @PathVariable Long id) {
        policyService.delete(id);
        return ApiResponse.success(null);
    }
}
