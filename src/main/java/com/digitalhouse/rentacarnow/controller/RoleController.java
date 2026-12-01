package com.digitalhouse.rentacarnow.controller;

import com.digitalhouse.rentacarnow.dto.ApiResponse;
import com.digitalhouse.rentacarnow.entity.Role;
import com.digitalhouse.rentacarnow.repository.RoleRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Roles", description = "Roles y permisos fijos del sistema (solo ADMIN, USER_ROLE_ASSIGN).")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/roles")
public class RoleController {

    private final RoleRepository roleRepository;

    public RoleController(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Operation(summary = "Listar roles con sus permisos",
            description = "Requiere permiso USER_ROLE_ASSIGN (ADMIN). Permisos fijos por seed; sin CRUD.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permiso USER_ROLE_ASSIGN")
    @GetMapping
    public ApiResponse<List<Role>> findAll() {
        return ApiResponse.success(roleRepository.findAll());
    }
}
