package com.digitalhouse.rentacarnow.controller;

import com.digitalhouse.rentacarnow.dto.ApiResponse;
import com.digitalhouse.rentacarnow.dto.ForgotPasswordRequest;
import com.digitalhouse.rentacarnow.dto.LoginRequest;
import com.digitalhouse.rentacarnow.dto.LoginResponse;
import com.digitalhouse.rentacarnow.dto.ResetPasswordRequest;
import com.digitalhouse.rentacarnow.entity.User;
import com.digitalhouse.rentacarnow.security.CurrentUserService;
import com.digitalhouse.rentacarnow.security.JwtService;
import com.digitalhouse.rentacarnow.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Tag(name = "Usuarios", description = "Registro, login, recupero de contraseña, roles, verificación y fotos de perfil.")
@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final CurrentUserService currentUserService;

    public UserController(UserService userService,
                          AuthenticationManager authenticationManager,
                          JwtService jwtService,
                          CurrentUserService currentUserService) {
        this.userService = userService;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.currentUserService = currentUserService;
    }

    @Operation(summary = "Listar usuarios", description = "ADMIN ve todos; OWNER solo sus EMPLOYEEs.")
    @SecurityRequirement(name = "bearerAuth")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permiso")
    @GetMapping
    public ApiResponse<List<User>> findAll() {
        return ApiResponse.success(userService.findAll(currentUserService.currentUser()));
    }

    @Operation(summary = "Buscar usuario por email")
    @SecurityRequirement(name = "bearerAuth")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Usuario inexistente")
    @GetMapping("/{email}")
    public ApiResponse<User> findByEmail(@Parameter(description = "Email del usuario", example = "user@rentacarnow.com") @PathVariable String email) {
        return ApiResponse.success(userService.findByEmail(email));
    }

    @Operation(summary = "Iniciar sesión", description = "Devuelve el JWT y el usuario. Usar el token en el botón Authorize.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Login correcto")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Credenciales inválidas")
    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@RequestBody LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user = userService.findByEmail(userDetails.getUsername());
        String token = jwtService.generateToken(userDetails);
        return ApiResponse.success(new LoginResponse(token, user));
    }

    @Operation(summary = "Registrar usuario (público)",
            description = "multipart/form-data. `role` opcional (USER|OWNER, default USER). `phone` WhatsApp opcional. `file` foto opcional.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos inválidos")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Rol no permitido en el registro")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Email ya registrado o teléfono inválido")
    @PostMapping
    public ApiResponse<User> createUser(@Parameter(description = "Nombre") @RequestParam String name,
                                        @Parameter(description = "Apellido") @RequestParam String lastName,
                                        @Parameter(description = "Email", example = "cliente@gmail.com") @RequestParam String email,
                                        @Parameter(description = "Contraseña (mín. 6)") @RequestParam String password,
                                        @Parameter(description = "Rol: USER u OWNER", example = "USER") @RequestParam(value = "role", required = false) String role,
                                        @Parameter(description = "WhatsApp opcional", example = "+5491155556666") @RequestParam(value = "phone", required = false) String phone,
                                        @Parameter(description = "Foto de perfil opcional") @RequestParam(value = "file", required = false) MultipartFile file) {
        User created = userService.createUser(name, lastName, email, password, role, phone, file);
        created.setPassword(null);
        return ApiResponse.success(created);
    }

    @Operation(summary = "Crear un EMPLOYEE", description = "Requiere permiso EMPLOYEE_MANAGE (OWNER verificado o ADMIN). multipart/form-data.")
    @SecurityRequirement(name = "bearerAuth")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos inválidos")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permiso EMPLOYEE_MANAGE")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Email ya registrado o teléfono inválido")
    @PostMapping("/employees")
    public ApiResponse<User> createEmployee(@Parameter(description = "Nombre") @RequestParam String name,
                                            @Parameter(description = "Apellido") @RequestParam String lastName,
                                            @Parameter(description = "Email") @RequestParam String email,
                                            @Parameter(description = "Contraseña (mín. 6)") @RequestParam String password,
                                            @Parameter(description = "WhatsApp opcional", example = "+5491155556666") @RequestParam(value = "phone", required = false) String phone,
                                            @Parameter(description = "Foto de perfil opcional") @RequestParam(value = "file", required = false) MultipartFile file) {
        User created = userService.createEmployee(name, lastName, email, password, phone, file, currentUserService.currentUser());
        created.setPassword(null);
        return ApiResponse.success(created);
    }

    @Operation(summary = "Solicitar recupero de contraseña (público)",
            description = "Siempre responde 200 aunque el email no exista (no enumera usuarios). Envía el link por mail.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Solicitud procesada")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Email inválido")
    @PostMapping("/forgot-password")
    public ApiResponse<Void> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        userService.requestPasswordReset(request.email());
        return ApiResponse.success(null);
    }

    @Operation(summary = "Restablecer contraseña (público)", description = "Requiere el token recibido por mail. Contraseña 8-100 caracteres.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Contraseña actualizada")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos inválidos")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Token inválido o expirado")
    @PostMapping("/reset-password")
    public ApiResponse<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        userService.resetPassword(request.token(), request.password());
        return ApiResponse.success(null);
    }

    @Operation(summary = "Verificar un OWNER", description = "Requiere permiso OWNER_VERIFY (ADMIN).")
    @SecurityRequirement(name = "bearerAuth")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permiso OWNER_VERIFY")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "El usuario no es OWNER")
    @PutMapping("/{id}/verify")
    public ApiResponse<User> verifyUser(@Parameter(description = "Id del usuario") @PathVariable Long id) {
        return ApiResponse.success(userService.verifyUser(id));
    }

    @Operation(summary = "Asignar rol", description = "Requiere permiso USER_ROLE_ASSIGN (ADMIN). EMPLOYEE exige `ownerId`.")
    @SecurityRequirement(name = "bearerAuth")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permiso USER_ROLE_ASSIGN")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Rol inválido o EMPLOYEE sin ownerId")
    @PutMapping("/{id}/role")
    public ApiResponse<User> assignRole(@Parameter(description = "Id del usuario") @PathVariable Long id,
                                        @RequestBody AssignRoleRequest request) {
        return ApiResponse.success(userService.assignRole(
                id, request.role(), request.ownerId(), currentUserService.currentUser()));
    }

    private User requireCurrentUser() {
        return currentUserService.currentUser();
    }

    private void assertCanModifyPhoto(Long id) {
        User target = userService.findById(id);
        User current = requireCurrentUser();
        if (!current.hasRole("ADMIN") && !current.getEmail().equals(target.getEmail())) {
            throw new AccessDeniedException("No tenés permiso para cambiar esta foto.");
        }
    }

    @Operation(summary = "Subir o reemplazar foto de perfil", description = "ADMIN o el propio usuario. multipart/form-data campo `file`.")
    @SecurityRequirement(name = "bearerAuth")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permiso sobre el usuario")
    @PostMapping("/{id}/photo")
    public ApiResponse<User> uploadPhoto(@Parameter(description = "Id del usuario") @PathVariable Long id,
                                         @Parameter(description = "Archivo de imagen") @RequestParam("file") MultipartFile file) {
        assertCanModifyPhoto(id);
        return ApiResponse.success(userService.uploadPhoto(id, file));
    }

    @Operation(summary = "Eliminar foto de perfil", description = "ADMIN o el propio usuario.")
    @SecurityRequirement(name = "bearerAuth")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permiso sobre el usuario")
    @DeleteMapping("/{id}/photo")
    public ApiResponse<User> deletePhoto(@Parameter(description = "Id del usuario") @PathVariable Long id) {
        assertCanModifyPhoto(id);
        return ApiResponse.success(userService.deletePhoto(id));
    }

    @Operation(summary = "Borrar usuario", description = "ADMIN o OWNER (solo sus EMPLOYEEs).")
    @SecurityRequirement(name = "bearerAuth")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permiso")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Usuario inexistente")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteById(@Parameter(description = "Id del usuario") @PathVariable Integer id) {
        userService.deleteById(id, requireCurrentUser());
        return ApiResponse.success(null);
    }

    @Operation(summary = "Actualizar usuario", description = "ADMIN cualquiera; OWNER sus EMPLOYEEs; el propio usuario sus datos. El rol NO se cambia por acá.")
    @SecurityRequirement(name = "bearerAuth")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No autenticado")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permiso")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Email/teléfono inválido o intento de cambiar rol")
    @PutMapping("/{id}")
    public ApiResponse<User> updateUser(@Parameter(description = "Id del usuario") @PathVariable Long id, @RequestBody User user) {
        user.setId(id);
        return ApiResponse.success(userService.updateUser(user, requireCurrentUser()));
    }
}
