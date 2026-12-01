package com.digitalhouse.rentacarnow.service;

import com.digitalhouse.rentacarnow.entity.User;
import com.digitalhouse.rentacarnow.support.TestFixtures;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PermissionServiceTest {

    private final PermissionService permissionService = new PermissionService();

    @Test
    void hasPermission_concedeSiElRolTieneElPermiso() {
        User owner = TestFixtures.owner(5L, true, PermissionService.CAR_CREATE);

        assertThat(permissionService.hasPermission(owner, PermissionService.CAR_CREATE)).isTrue();
    }

    @Test
    void hasPermission_niegaSiElRolNoTieneElPermiso() {
        User user = TestFixtures.user(10L, "USER");

        assertThat(permissionService.hasPermission(user, PermissionService.CAR_CREATE)).isFalse();
    }

    @Test
    void hasPermission_ownerNoVerificadoNoPuedeGestionarFlotaPeroSiNivelUsuario() {
        User owner = TestFixtures.owner(5L, false,
                PermissionService.CAR_CREATE, PermissionService.RESERVATION_CREATE);

        assertThat(permissionService.hasPermission(owner, PermissionService.CAR_CREATE)).isFalse();
        assertThat(permissionService.hasPermission(owner, PermissionService.RESERVATION_CREATE)).isTrue();
    }

    @Test
    void hasPermission_devuelveFalseParaUsuarioNulo() {
        assertThat(permissionService.hasPermission(null, PermissionService.CAR_CREATE)).isFalse();
    }

    @Test
    void require_lanzaMensajeDePendienteDeVerificacion() {
        User owner = TestFixtures.owner(5L, false, PermissionService.CAR_CREATE);

        assertThatThrownBy(() -> permissionService.require(owner, PermissionService.CAR_CREATE))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("pendiente de verificación");
    }

    @Test
    void require_lanzaMensajeDePermisoFaltante() {
        User user = TestFixtures.user(10L, "USER");

        assertThatThrownBy(() -> permissionService.require(user, PermissionService.CAR_CREATE))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining(PermissionService.CAR_CREATE);
    }

    @Test
    void isAdmin_soloVerdaderoParaAdmin() {
        assertThat(permissionService.isAdmin(TestFixtures.user(1L, "ADMIN"))).isTrue();
        assertThat(permissionService.isAdmin(TestFixtures.user(10L, "USER"))).isFalse();
    }

    @Test
    void isStaff_verdaderoConPermisoDeDespacho() {
        User owner = TestFixtures.owner(5L, true, PermissionService.DISPATCH_RESERVATION);

        assertThat(permissionService.isStaff(owner)).isTrue();
        assertThat(permissionService.isStaff(TestFixtures.user(10L, "USER"))).isFalse();
    }
}
