package com.digitalhouse.rentacarnow.service;

import com.digitalhouse.rentacarnow.entity.Car;
import com.digitalhouse.rentacarnow.entity.Reservation;
import com.digitalhouse.rentacarnow.entity.ReservationStatus;
import com.digitalhouse.rentacarnow.entity.User;
import com.digitalhouse.rentacarnow.event.ReservationCreatedEvent;
import com.digitalhouse.rentacarnow.exception.ConflictException;
import com.digitalhouse.rentacarnow.repository.CarRepository;
import com.digitalhouse.rentacarnow.repository.ReservationRepository;
import com.digitalhouse.rentacarnow.repository.UserRepository;
import com.digitalhouse.rentacarnow.support.TestFixtures;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservationServiceImplTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private CarRepository carRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private EntityManager entityManager;

    @Mock
    private PermissionService permissionService;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private ReservationServiceImpl reservationService;

    private static Instant alignedFuture(long hoursFromNow) {
        return Instant.now().truncatedTo(ChronoUnit.HOURS).plus(hoursFromNow, ChronoUnit.HOURS);
    }

    private void stubCreate(Long carId, Long userId, Car car, User user, boolean overlap) {
        when(carRepository.findById(carId)).thenReturn(Optional.of(car));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(reservationRepository.existsOverlapWithBuffer(eq(carId), any(), any(), eq(null))).thenReturn(overlap);
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void createReservation_calculaPrecioSinDescuento() {
        User requester = TestFixtures.user(10L, "USER");
        Car car = TestFixtures.car(1L, TestFixtures.owner(5L, true), 100.0, true);
        Instant start = alignedFuture(2);
        Instant end = start.plus(2, ChronoUnit.HOURS);
        stubCreate(1L, 10L, car, requester, false);

        Reservation result = reservationService.createReservation(start, end, 1L, 10L, requester);

        assertThat(result.getTotalPrice()).isEqualByComparingTo(new BigDecimal("200.00"));
        assertThat(result.getStatus()).isEqualTo(ReservationStatus.PENDING);
        assertThat(result.getCar()).isSameAs(car);
        verify(eventPublisher).publishEvent(any(ReservationCreatedEvent.class));
    }

    @Test
    void createReservation_aplicaDescuentoMayorA48h() {
        User requester = TestFixtures.user(10L, "USER");
        Car car = TestFixtures.car(1L, TestFixtures.owner(5L, true), 100.0, true);
        Instant start = alignedFuture(2);
        Instant end = start.plus(49, ChronoUnit.HOURS);
        stubCreate(1L, 10L, car, requester, false);

        Reservation result = reservationService.createReservation(start, end, 1L, 10L, requester);

        assertThat(result.getTotalPrice()).isEqualByComparingTo(new BigDecimal("4410.00"));
    }

    @Test
    void createReservation_rechazaDuracionMenorAUnaHora() {
        User requester = TestFixtures.user(10L, "USER");
        Instant start = alignedFuture(2);
        Instant end = start.plus(30, ChronoUnit.MINUTES);

        assertThatThrownBy(() -> reservationService.createReservation(start, end, 1L, 10L, requester))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("duración mínima");
    }

    @Test
    void createReservation_rechazaMinutosNoAlineadosAMediaHora() {
        User requester = TestFixtures.user(10L, "USER");
        Instant start = alignedFuture(2).plus(15, ChronoUnit.MINUTES);
        Instant end = start.plus(2, ChronoUnit.HOURS);

        assertThatThrownBy(() -> reservationService.createReservation(start, end, 1L, 10L, requester))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("media hora");
    }

    @Test
    void createReservation_rechazaInicioEnElPasado() {
        User requester = TestFixtures.user(10L, "USER");
        Instant start = Instant.parse("2020-01-01T10:00:00Z");
        Instant end = Instant.parse("2020-01-01T12:00:00Z");

        assertThatThrownBy(() -> reservationService.createReservation(start, end, 1L, 10L, requester))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("pasado");
    }

    @Test
    void createReservation_rechazaFinAnteriorAlInicio() {
        User requester = TestFixtures.user(10L, "USER");
        Instant start = alignedFuture(5);
        Instant end = start.minus(2, ChronoUnit.HOURS);

        assertThatThrownBy(() -> reservationService.createReservation(start, end, 1L, 10L, requester))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("posterior");
    }

    @Test
    void createReservation_rechazaAutoNoDisponible() {
        User requester = TestFixtures.user(10L, "USER");
        Car car = TestFixtures.car(1L, TestFixtures.owner(5L, true), 100.0, false);
        Instant start = alignedFuture(2);
        Instant end = start.plus(2, ChronoUnit.HOURS);
        when(carRepository.findById(1L)).thenReturn(Optional.of(car));

        assertThatThrownBy(() -> reservationService.createReservation(start, end, 1L, 10L, requester))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("no está disponible");
    }

    @Test
    void createReservation_usuarioNoPuedeReservarParaOtro() {
        User requester = TestFixtures.user(10L, "USER");
        Instant start = alignedFuture(2);
        Instant end = start.plus(2, ChronoUnit.HOURS);

        assertThatThrownBy(() -> reservationService.createReservation(start, end, 1L, 11L, requester))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("para sí mismo");
    }

    @Test
    void createReservation_rechazaSolapeConBuffer() {
        User requester = TestFixtures.user(10L, "USER");
        Car car = TestFixtures.car(1L, TestFixtures.owner(5L, true), 100.0, true);
        Instant start = alignedFuture(2);
        Instant end = start.plus(2, ChronoUnit.HOURS);
        when(carRepository.findById(1L)).thenReturn(Optional.of(car));
        when(userRepository.findById(10L)).thenReturn(Optional.of(requester));
        when(reservationRepository.existsOverlapWithBuffer(eq(1L), any(), any(), eq(null))).thenReturn(true);

        assertThatThrownBy(() -> reservationService.createReservation(start, end, 1L, 10L, requester))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("reserva en ese rango");
    }

    @Test
    void dispatch_pasaDePendingADispatched() {
        User requester = TestFixtures.user(1L, "ADMIN");
        Reservation reservation = TestFixtures.reservation(100L, TestFixtures.user(10L, "USER"),
                TestFixtures.car(1L, TestFixtures.owner(5L, true), 100.0, true), ReservationStatus.PENDING);
        when(reservationRepository.findById(100L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(inv -> inv.getArgument(0));

        Reservation result = reservationService.dispatchReservation(100L, requester);

        assertThat(result.getStatus()).isEqualTo(ReservationStatus.DISPATCHED);
        assertThat(result.getDispatchedAt()).isNotNull();
        assertThat(result.getDispatchedBy()).isSameAs(requester);
    }

    @Test
    void dispatch_rechazaEstadoNoPending() {
        User requester = TestFixtures.user(1L, "ADMIN");
        Reservation reservation = TestFixtures.reservation(100L, TestFixtures.user(10L, "USER"),
                TestFixtures.car(1L, TestFixtures.owner(5L, true), 100.0, true), ReservationStatus.DISPATCHED);
        when(reservationRepository.findById(100L)).thenReturn(Optional.of(reservation));

        assertThatThrownBy(() -> reservationService.dispatchReservation(100L, requester))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("PENDING");
    }

    @Test
    void dispatch_usuarioNoStaffEsRechazado() {
        User requester = TestFixtures.user(10L, "USER");
        Reservation reservation = TestFixtures.reservation(100L, requester,
                TestFixtures.car(1L, TestFixtures.owner(5L, true), 100.0, true), ReservationStatus.PENDING);
        when(reservationRepository.findById(100L)).thenReturn(Optional.of(reservation));

        assertThatThrownBy(() -> reservationService.dispatchReservation(100L, requester))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void complete_pasaDeDispatchedACompleted() {
        User requester = TestFixtures.user(1L, "ADMIN");
        Reservation reservation = TestFixtures.reservation(100L, TestFixtures.user(10L, "USER"),
                TestFixtures.car(1L, TestFixtures.owner(5L, true), 100.0, true), ReservationStatus.DISPATCHED);
        when(reservationRepository.findById(100L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(inv -> inv.getArgument(0));

        Reservation result = reservationService.completeReservation(100L, requester);

        assertThat(result.getStatus()).isEqualTo(ReservationStatus.COMPLETED);
        assertThat(result.getCompletedAt()).isNotNull();
        assertThat(result.getCompletedBy()).isSameAs(requester);
    }

    @Test
    void complete_rechazaEstadoNoDispatched() {
        User requester = TestFixtures.user(1L, "ADMIN");
        Reservation reservation = TestFixtures.reservation(100L, TestFixtures.user(10L, "USER"),
                TestFixtures.car(1L, TestFixtures.owner(5L, true), 100.0, true), ReservationStatus.PENDING);
        when(reservationRepository.findById(100L)).thenReturn(Optional.of(reservation));

        assertThatThrownBy(() -> reservationService.completeReservation(100L, requester))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("DISPATCHED");
    }

    @Test
    void cancel_usuarioCancelaSuReservaPending() {
        User requester = TestFixtures.user(10L, "USER");
        Reservation reservation = TestFixtures.reservation(100L, requester,
                TestFixtures.car(1L, TestFixtures.owner(5L, true), 100.0, true), ReservationStatus.PENDING);
        when(reservationRepository.findById(100L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(inv -> inv.getArgument(0));

        Reservation result = reservationService.cancelReservation(100L, requester);

        assertThat(result.getStatus()).isEqualTo(ReservationStatus.CANCELLED);
        assertThat(result.getCancelledAt()).isNotNull();
    }

    @Test
    void cancel_usuarioNoPuedeCancelarDispatched() {
        User requester = TestFixtures.user(10L, "USER");
        Reservation reservation = TestFixtures.reservation(100L, requester,
                TestFixtures.car(1L, TestFixtures.owner(5L, true), 100.0, true), ReservationStatus.DISPATCHED);
        when(reservationRepository.findById(100L)).thenReturn(Optional.of(reservation));

        assertThatThrownBy(() -> reservationService.cancelReservation(100L, requester))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("PENDING");
    }

    @Test
    void cancel_rechazaReservaCompleted() {
        User requester = TestFixtures.user(1L, "ADMIN");
        Reservation reservation = TestFixtures.reservation(100L, TestFixtures.user(10L, "USER"),
                TestFixtures.car(1L, TestFixtures.owner(5L, true), 100.0, true), ReservationStatus.COMPLETED);
        when(reservationRepository.findById(100L)).thenReturn(Optional.of(reservation));

        assertThatThrownBy(() -> reservationService.cancelReservation(100L, requester))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("COMPLETED");
    }

    @Test
    void revert_dispatchedVuelveAPendingYLimpiaAuditoria() {
        User requester = TestFixtures.user(1L, "ADMIN");
        Reservation reservation = TestFixtures.reservation(100L, TestFixtures.user(10L, "USER"),
                TestFixtures.car(1L, TestFixtures.owner(5L, true), 100.0, true), ReservationStatus.DISPATCHED);
        reservation.setDispatchedAt(Instant.now());
        reservation.setDispatchedBy(requester);
        when(reservationRepository.findById(100L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(inv -> inv.getArgument(0));

        Reservation result = reservationService.revertReservation(100L, requester);

        assertThat(result.getStatus()).isEqualTo(ReservationStatus.PENDING);
        assertThat(result.getDispatchedAt()).isNull();
        assertThat(result.getDispatchedBy()).isNull();
    }

    @Test
    void revert_completedVuelveADispatched() {
        User requester = TestFixtures.user(1L, "ADMIN");
        Reservation reservation = TestFixtures.reservation(100L, TestFixtures.user(10L, "USER"),
                TestFixtures.car(1L, TestFixtures.owner(5L, true), 100.0, true), ReservationStatus.COMPLETED);
        reservation.setCompletedAt(Instant.now());
        reservation.setCompletedBy(requester);
        when(reservationRepository.findById(100L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(inv -> inv.getArgument(0));

        Reservation result = reservationService.revertReservation(100L, requester);

        assertThat(result.getStatus()).isEqualTo(ReservationStatus.DISPATCHED);
        assertThat(result.getCompletedAt()).isNull();
        assertThat(result.getCompletedBy()).isNull();
    }

    @Test
    void revert_cancelledVuelveAPending() {
        User requester = TestFixtures.user(1L, "ADMIN");
        Reservation reservation = TestFixtures.reservation(100L, TestFixtures.user(10L, "USER"),
                TestFixtures.car(1L, TestFixtures.owner(5L, true), 100.0, true), ReservationStatus.CANCELLED);
        reservation.setCancelledAt(Instant.now());
        when(reservationRepository.findById(100L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(inv -> inv.getArgument(0));

        Reservation result = reservationService.revertReservation(100L, requester);

        assertThat(result.getStatus()).isEqualTo(ReservationStatus.PENDING);
        assertThat(result.getCancelledAt()).isNull();
    }

    @Test
    void revert_rechazaReservaPending() {
        User requester = TestFixtures.user(1L, "ADMIN");
        Reservation reservation = TestFixtures.reservation(100L, TestFixtures.user(10L, "USER"),
                TestFixtures.car(1L, TestFixtures.owner(5L, true), 100.0, true), ReservationStatus.PENDING);
        when(reservationRepository.findById(100L)).thenReturn(Optional.of(reservation));

        assertThatThrownBy(() -> reservationService.revertReservation(100L, requester))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("DISPATCHED/COMPLETED/CANCELLED");
    }

    @Test
    void delete_ownerAjenoEsRechazado() {
        User requester = TestFixtures.user(6L, "OWNER");
        Reservation reservation = TestFixtures.reservation(100L, TestFixtures.user(10L, "USER"),
                TestFixtures.car(1L, TestFixtures.owner(5L, true), 100.0, true), ReservationStatus.PENDING);
        when(reservationRepository.findById(100L)).thenReturn(Optional.of(reservation));

        assertThatThrownBy(() -> reservationService.deleteReservationById(100L, requester))
                .isInstanceOf(AccessDeniedException.class);
        verify(reservationRepository, never()).deleteById(any());
    }
}
