package com.digitalhouse.rentacarnow.support;

import com.digitalhouse.rentacarnow.entity.Car;
import com.digitalhouse.rentacarnow.entity.Category;
import com.digitalhouse.rentacarnow.entity.Feature;
import com.digitalhouse.rentacarnow.entity.Permission;
import com.digitalhouse.rentacarnow.entity.Reservation;
import com.digitalhouse.rentacarnow.entity.ReservationStatus;
import com.digitalhouse.rentacarnow.entity.Role;
import com.digitalhouse.rentacarnow.entity.User;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public final class TestFixtures {

    private TestFixtures() {
    }

    public static Permission permission(String code) {
        Permission permission = new Permission();
        permission.setCode(code);
        return permission;
    }

    public static Role role(String name, String... permissionCodes) {
        Role role = new Role();
        role.setName(name);
        Set<Permission> permissions = new HashSet<>();
        Arrays.stream(permissionCodes).map(TestFixtures::permission).forEach(permissions::add);
        role.setPermissions(permissions);
        return role;
    }

    public static User user(Long id, String roleName, boolean verified) {
        User user = new User();
        user.setId(id);
        user.setName("Nombre" + id);
        user.setLastName("Apellido" + id);
        user.setEmail("user" + id + "@mail.com");
        user.setRole(role(roleName));
        user.setVerified(verified);
        return user;
    }

    public static User user(Long id, String roleName) {
        return user(id, roleName, true);
    }

    public static User owner(Long id, boolean verified, String... permissionCodes) {
        User user = new User();
        user.setId(id);
        user.setName("Owner" + id);
        user.setLastName("Apellido" + id);
        user.setEmail("owner" + id + "@mail.com");
        user.setRole(role("OWNER", permissionCodes));
        user.setVerified(verified);
        return user;
    }

    public static Category category(Long id, String name) {
        Category category = new Category();
        category.setId(id);
        category.setName(name);
        return category;
    }

    public static Feature feature(Long id, String name) {
        Feature feature = new Feature();
        feature.setId(id);
        feature.setName(name);
        return feature;
    }

    public static Car car(Long id, User owner, double pricePerHour, boolean available) {
        Car car = new Car();
        car.setId(id);
        car.setPlate("AB" + id + "CD");
        car.setBrand("Marca");
        car.setModel("Modelo");
        car.setYear(2020);
        car.setPricePerDay(pricePerHour * 8);
        car.setPricePerHour(pricePerHour);
        car.setAvailable(available);
        car.setCategory(category(1L, "SUV"));
        car.setOwner(owner);
        return car;
    }

    public static Reservation reservation(Long id, User user, Car car, ReservationStatus status) {
        Reservation reservation = new Reservation();
        reservation.setId(id);
        reservation.setUser(user);
        reservation.setCar(car);
        reservation.setStatus(status);
        reservation.setStartAt(Instant.parse("2027-01-01T10:00:00Z"));
        reservation.setEndAt(Instant.parse("2027-01-01T12:00:00Z"));
        reservation.setTotalPrice(new BigDecimal("200.00"));
        return reservation;
    }
}
