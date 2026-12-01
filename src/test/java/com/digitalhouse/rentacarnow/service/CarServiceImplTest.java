package com.digitalhouse.rentacarnow.service;

import com.digitalhouse.rentacarnow.entity.Car;
import com.digitalhouse.rentacarnow.entity.Category;
import com.digitalhouse.rentacarnow.entity.Feature;
import com.digitalhouse.rentacarnow.entity.User;
import com.digitalhouse.rentacarnow.exception.ConflictException;
import com.digitalhouse.rentacarnow.repository.CarRepository;
import com.digitalhouse.rentacarnow.repository.CategoryRepository;
import com.digitalhouse.rentacarnow.repository.FeatureRepository;
import com.digitalhouse.rentacarnow.repository.RatingRepository;
import com.digitalhouse.rentacarnow.repository.UserRepository;
import com.digitalhouse.rentacarnow.support.TestFixtures;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CarServiceImplTest {

    @Mock
    private CarRepository carRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private FeatureRepository featureRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private RatingRepository ratingRepository;

    @Mock
    private FileStorageService fileStorageService;

    @Mock
    private PermissionService permissionService;

    @InjectMocks
    private CarServiceImpl carService;

    @Test
    void createCar_ownerSeAsignaASiMismo() {
        User requester = TestFixtures.owner(5L, true);
        Category category = TestFixtures.category(1L, "SUV");
        when(carRepository.findByPlate("AB123CD")).thenReturn(Optional.empty());
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(carRepository.save(any(Car.class))).thenAnswer(inv -> inv.getArgument(0));

        Car result = carService.createCar("AB123CD", "Marca", "Modelo", 2020, 800.0, 100.0, true, 1L, null, null, requester);

        assertThat(result.getOwner()).isSameAs(requester);
        assertThat(result.getCategory()).isSameAs(category);
        assertThat(result.getFeatures()).isEmpty();
    }

    @Test
    void createCar_employeeUsaElOwnerDeSuCuenta() {
        User ownerUser = TestFixtures.owner(5L, true);
        User requester = TestFixtures.user(7L, "EMPLOYEE");
        requester.setOwner(ownerUser);
        Category category = TestFixtures.category(1L, "SUV");
        when(carRepository.findByPlate("AB123CD")).thenReturn(Optional.empty());
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(carRepository.save(any(Car.class))).thenAnswer(inv -> inv.getArgument(0));

        Car result = carService.createCar("AB123CD", "Marca", "Modelo", 2020, 800.0, 100.0, true, 1L, null, null, requester);

        assertThat(result.getOwner()).isSameAs(ownerUser);
    }

    @Test
    void createCar_adminSinOwnerIdEsRechazado() {
        User requester = TestFixtures.user(1L, "ADMIN");
        Category category = TestFixtures.category(1L, "SUV");
        when(carRepository.findByPlate("AB123CD")).thenReturn(Optional.empty());
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));

        assertThatThrownBy(() -> carService.createCar("AB123CD", "Marca", "Modelo", 2020, 800.0, 100.0, true, 1L, null, null, requester))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("ownerId");
    }

    @Test
    void createCar_adminConOwnerQueNoEsOwnerEsRechazado() {
        User requester = TestFixtures.user(1L, "ADMIN");
        User notAnOwner = TestFixtures.user(9L, "USER");
        Category category = TestFixtures.category(1L, "SUV");
        when(carRepository.findByPlate("AB123CD")).thenReturn(Optional.empty());
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(userRepository.findById(9L)).thenReturn(Optional.of(notAnOwner));

        assertThatThrownBy(() -> carService.createCar("AB123CD", "Marca", "Modelo", 2020, 800.0, 100.0, true, 1L, null, 9L, requester))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("OWNER");
    }

    @Test
    void createCar_rechazaPatenteDuplicada() {
        User requester = TestFixtures.owner(5L, true);
        Car existing = TestFixtures.car(1L, requester, 100.0, true);
        when(carRepository.findByPlate("AB123CD")).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> carService.createCar("AB123CD", "Marca", "Modelo", 2020, 800.0, 100.0, true, 1L, null, null, requester))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("patente");
    }

    @Test
    void createCar_rechazaCategoriaInexistente() {
        User requester = TestFixtures.owner(5L, true);
        when(carRepository.findByPlate("AB123CD")).thenReturn(Optional.empty());
        when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> carService.createCar("AB123CD", "Marca", "Modelo", 2020, 800.0, 100.0, true, 1L, null, null, requester))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("categoría");
    }

    @Test
    void createCar_rechazaFeaturesInexistentesConSusIds() {
        User requester = TestFixtures.owner(5L, true);
        Category category = TestFixtures.category(1L, "SUV");
        Feature feature1 = TestFixtures.feature(1L, "WiFi");
        when(carRepository.findByPlate("AB123CD")).thenReturn(Optional.empty());
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(featureRepository.findAllById(any())).thenReturn(List.of(feature1));

        assertThatThrownBy(() -> carService.createCar("AB123CD", "Marca", "Modelo", 2020, 800.0, 100.0, true, 1L, Set.of(1L, 2L), null, requester))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("2");
    }

    @Test
    void deleteCarById_borraRatingsYArchivos() {
        User requester = TestFixtures.user(1L, "ADMIN");
        Car car = TestFixtures.car(1L, TestFixtures.owner(5L, true), 100.0, true);
        car.getImagePaths().add("/uploads/a.jpg");
        when(carRepository.findById(1L)).thenReturn(Optional.of(car));

        carService.deleteCarById(1L, requester);

        verify(ratingRepository).deleteByCar_Id(1L);
        verify(fileStorageService).deleteFile("/uploads/a.jpg");
        verify(carRepository).deleteById(1L);
    }

    @Test
    void deleteCarById_ownerAjenoEsRechazado() {
        User requester = TestFixtures.user(6L, "OWNER");
        Car car = TestFixtures.car(1L, TestFixtures.owner(5L, true), 100.0, true);
        when(carRepository.findById(1L)).thenReturn(Optional.of(car));

        assertThatThrownBy(() -> carService.deleteCarById(1L, requester))
                .isInstanceOf(AccessDeniedException.class);
        verify(carRepository, never()).deleteById(any());
    }

    @Test
    void findRandom_limitNuloUsaDiez() {
        carService.findRandom(null, true, null, null, null, null, null);

        verify(carRepository).findRandomWithSearch(10, true, null, null, null, null, null);
    }

    @Test
    void findRandom_limitMayorACincuentaSeCapea() {
        carService.findRandom(100, true, null, null, null, null, null);

        verify(carRepository).findRandomWithSearch(50, true, null, null, null, null, null);
    }

    @Test
    void findRandom_limitNoPositivoDevuelveVacioSinConsultar() {
        List<Car> result = carService.findRandom(0, true, null, null, null, null, null);

        assertThat(result).isEmpty();
        verifyNoInteractions(carRepository);
    }
}
