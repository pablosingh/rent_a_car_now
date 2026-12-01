package com.digitalhouse.rentacarnow.controller;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Asignación de rol a un usuario (solo ADMIN).")
public record AssignRoleRequest(
        @Schema(description = "Rol a asignar: USER, OWNER, EMPLOYEE o ADMIN", example = "EMPLOYEE") String role,
        @Schema(description = "Id del OWNER (obligatorio si el rol es EMPLOYEE)", example = "5") Long ownerId
) {
}
