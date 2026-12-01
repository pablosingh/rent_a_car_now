package com.digitalhouse.rentacarnow.controller;

import com.digitalhouse.rentacarnow.dto.ApiResponse;
import com.digitalhouse.rentacarnow.entity.Category;
import com.digitalhouse.rentacarnow.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Categorías", description = "Categorías de autos. Lectura pública; CRUD solo ADMIN (CATALOG_MANAGE).")
@RestController
@RequestMapping("/api/categories")
public class CategoryController {
    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @Operation(summary = "Listar categorías (público)")
    @GetMapping
    public ApiResponse<List<Category>> findAll() {
        return ApiResponse.success(categoryService.findAll());
    }

    @Operation(summary = "Crear una categoría", description = "Solo ADMIN (CATALOG_MANAGE).")
    @SecurityRequirement(name = "bearerAuth")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permiso CATALOG_MANAGE")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "La categoría ya existe")
    @PostMapping
    public ApiResponse<Category> create(@Parameter(description = "Nombre de la categoría", example = "SUV") @RequestParam String name,
                                        @Parameter(description = "Descripción opcional") @RequestParam(value = "description", required = false) String description) {
        return ApiResponse.success(categoryService.create(name, description));
    }

    @Operation(summary = "Actualizar una categoría", description = "Solo ADMIN (CATALOG_MANAGE).")
    @SecurityRequirement(name = "bearerAuth")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permiso CATALOG_MANAGE")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Categoría inexistente")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Nombre duplicado")
    @PutMapping("/{id}")
    public ApiResponse<Category> update(@Parameter(description = "Id de la categoría") @PathVariable Long id,
                                        @Parameter(description = "Nombre de la categoría", example = "SUV") @RequestParam String name,
                                        @Parameter(description = "Descripción opcional") @RequestParam(value = "description", required = false) String description) {
        return ApiResponse.success(categoryService.update(id, name, description));
    }

    @Operation(summary = "Borrar una categoría (cascada)",
            description = "Solo ADMIN (CATALOG_MANAGE). Borra también todos los autos de la categoría y sus reservas/favoritos/ratings.")
    @SecurityRequirement(name = "bearerAuth")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permiso CATALOG_MANAGE")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Categoría inexistente")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@Parameter(description = "Id de la categoría") @PathVariable Long id) {
        categoryService.delete(id);
        return ApiResponse.success(null);
    }
}
