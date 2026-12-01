package com.digitalhouse.rentacarnow.event;

import com.digitalhouse.rentacarnow.service.MailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class ReservationCreatedEventListener {

    private static final Logger log = LoggerFactory.getLogger(ReservationCreatedEventListener.class);

    private final MailService mailService;

    public ReservationCreatedEventListener(MailService mailService) {
        this.mailService = mailService;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onReservationCreated(ReservationCreatedEvent event) {
        try {
            mailService.sendReservationConfirmationToUser(event.reservation());
        } catch (Exception e) {
            log.warn("No se pudo enviar la confirmación al cliente de la reserva {}: {}",
                    event.reservation().getId(), e.getMessage());
        }
        try {
            mailService.sendReservationConfirmationToOwner(event.reservation());
        } catch (Exception e) {
            log.warn("No se pudo enviar la notificación al dueño de la reserva {}: {}",
                    event.reservation().getId(), e.getMessage());
        }
    }
}
