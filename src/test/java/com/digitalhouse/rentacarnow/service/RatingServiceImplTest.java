package com.digitalhouse.rentacarnow.service;

import com.digitalhouse.rentacarnow.dto.RatingRequest;
import com.digitalhouse.rentacarnow.entity.Rating;
import com.digitalhouse.rentacarnow.entity.Reservation;
import com.digitalhouse.rentacarnow.entity.ReservationStatus;
import com.digitalhouse.rentacarnow.entity.User;
import com.digitalhouse.rentacarnow.exception.ConflictException;
import com.digitalhouse.rentacarnow.repository.RatingRepository;
import com.digitalhouse.rentacarnow.repository.ReservationRepository;
import com.digitalhouse.rentacarnow.support.TestFixtures;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RatingServiceImplTest {

    @Mock
    private RatingRepository ratingRepository;

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private PermissionService permissionService;

    @InjectMocks
    private RatingServiceImpl ratingService;

    private Reservation completedReservation(User user) {
        return TestFixtures.reservation(100L, user,
                TestFixtures.car(1L, TestFixtures.owner(5L, true), 100.0, true), ReservationStatus.COMPLETED);
    }

    @Test
    void create_guardaPuntuacionDeReservaCompleted() {
        User requester = TestFixtures.user(10L, "USER");
        Reservation reservation = completedReservation(requester);
        when(reservationRepository.findById(100L)).thenReturn(Optional.of(reservation));
        when(ratingRepository.existsByReservation_Id(100L)).thenReturn(false);
        when(ratingRepository.save(any(Rating.class))).thenAnswer(inv -> inv.getArgument(0));

        Rating result = ratingService.create(new RatingRequest(100L, 5, "Excelente"), requester);

        assertThat(result.getScore()).isEqualTo(5);
        assertThat(result.getComment()).isEqualTo("Excelente");
        assertThat(result.getUser()).isSameAs(requester);
        assertThat(result.getCar()).isSameAs(reservation.getCar());
        assertThat(result.getReservation()).isSameAs(reservation);
    }

    @Test
    void create_usuarioAjenoEsRechazado() {
        User owner = TestFixtures.user(10L, "USER");
        User requester = TestFixtures.user(11L, "USER");
        when(reservationRepository.findById(100L)).thenReturn(Optional.of(completedReservation(owner)));

        assertThatThrownBy(() -> ratingService.create(new RatingRequest(100L, 5, null), requester))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void create_rechazaReservaNoCompleted() {
        User requester = TestFixtures.user(10L, "USER");
        Reservation reservation = TestFixtures.reservation(100L, requester,
                TestFixtures.car(1L, TestFixtures.owner(5L, true), 100.0, true), ReservationStatus.PENDING);
        when(reservationRepository.findById(100L)).thenReturn(Optional.of(reservation));

        assertThatThrownBy(() -> ratingService.create(new RatingRequest(100L, 5, null), requester))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("COMPLETED");
    }

    @Test
    void create_rechazaReservaYaPuntuada() {
        User requester = TestFixtures.user(10L, "USER");
        when(reservationRepository.findById(100L)).thenReturn(Optional.of(completedReservation(requester)));
        when(ratingRepository.existsByReservation_Id(100L)).thenReturn(true);

        assertThatThrownBy(() -> ratingService.create(new RatingRequest(100L, 5, null), requester))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("ya fue puntuada");
    }

    @Test
    void create_rechazaScoreFueraDeRango() {
        User requester = TestFixtures.user(10L, "USER");
        when(reservationRepository.findById(100L)).thenReturn(Optional.of(completedReservation(requester)));
        when(ratingRepository.existsByReservation_Id(100L)).thenReturn(false);

        assertThatThrownBy(() -> ratingService.create(new RatingRequest(100L, 6, null), requester))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("entre 1 y 5");
    }

    @Test
    void update_permiteAlDuenioEditar() {
        User requester = TestFixtures.user(10L, "USER");
        Rating rating = new Rating();
        rating.setId(50L);
        rating.setUser(requester);
        rating.setScore(3);
        when(ratingRepository.findById(50L)).thenReturn(Optional.of(rating));
        when(ratingRepository.save(any(Rating.class))).thenAnswer(inv -> inv.getArgument(0));

        Rating result = ratingService.update(50L, 4, "Mejoró", requester);

        assertThat(result.getScore()).isEqualTo(4);
        assertThat(result.getComment()).isEqualTo("Mejoró");
    }

    @Test
    void update_usuarioAjenoEsRechazado() {
        User requester = TestFixtures.user(11L, "USER");
        Rating rating = new Rating();
        rating.setId(50L);
        rating.setUser(TestFixtures.user(10L, "USER"));
        when(ratingRepository.findById(50L)).thenReturn(Optional.of(rating));

        assertThatThrownBy(() -> ratingService.update(50L, 4, null, requester))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void update_rechazaScoreInvalido() {
        User requester = TestFixtures.user(10L, "USER");
        Rating rating = new Rating();
        rating.setId(50L);
        rating.setUser(requester);
        when(ratingRepository.findById(50L)).thenReturn(Optional.of(rating));

        assertThatThrownBy(() -> ratingService.update(50L, 0, null, requester))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("entre 1 y 5");
    }

    @Test
    void delete_permiteAlDuenioBorrar() {
        User requester = TestFixtures.user(10L, "USER");
        Rating rating = new Rating();
        rating.setId(50L);
        rating.setUser(requester);
        when(ratingRepository.findById(50L)).thenReturn(Optional.of(rating));

        ratingService.delete(50L, requester);

        verify(ratingRepository).delete(rating);
    }

    @Test
    void delete_usuarioAjenoEsRechazado() {
        User requester = TestFixtures.user(11L, "USER");
        Rating rating = new Rating();
        rating.setId(50L);
        rating.setUser(TestFixtures.user(10L, "USER"));
        when(ratingRepository.findById(50L)).thenReturn(Optional.of(rating));

        assertThatThrownBy(() -> ratingService.delete(50L, requester))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void averageByCar_redondeaAUnaDecimal() {
        when(ratingRepository.findAverageByCarId(1L)).thenReturn(4.26);
        when(ratingRepository.countByCarId(1L)).thenReturn(3L);

        Map<String, Object> result = ratingService.averageByCar(1L);

        assertThat(result.get("average")).isEqualTo(4.3);
        assertThat(result.get("count")).isEqualTo(3L);
    }

    @Test
    void averageByCar_sinPuntuacionesDevuelveCero() {
        when(ratingRepository.findAverageByCarId(1L)).thenReturn(null);
        when(ratingRepository.countByCarId(1L)).thenReturn(0L);

        Map<String, Object> result = ratingService.averageByCar(1L);

        assertThat(result.get("average")).isEqualTo(0.0);
        assertThat(result.get("count")).isEqualTo(0L);
    }
}
