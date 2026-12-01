package com.digitalhouse.rentacarnow.event;

import com.digitalhouse.rentacarnow.entity.Reservation;

public record ReservationCreatedEvent(Reservation reservation) {
}
