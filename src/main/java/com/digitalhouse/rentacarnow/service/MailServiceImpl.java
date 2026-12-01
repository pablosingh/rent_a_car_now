package com.digitalhouse.rentacarnow.service;

import com.digitalhouse.rentacarnow.entity.Car;
import com.digitalhouse.rentacarnow.entity.Reservation;
import com.digitalhouse.rentacarnow.entity.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Service
public class MailServiceImpl implements MailService {

    private static final Logger log = LoggerFactory.getLogger(MailServiceImpl.class);
    private static final ZoneId ZONE = ZoneId.of("America/Argentina/Buenos_Aires");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final JavaMailSender mailSender;
    private final String from;
    private final String fromName;
    private final boolean enabled;

    public MailServiceImpl(JavaMailSender mailSender,
                           @Value("${app.mail.from}") String from,
                           @Value("${app.mail.from-name}") String fromName,
                           @Value("${app.mail.enabled}") boolean enabled) {
        this.mailSender = mailSender;
        this.from = from;
        this.fromName = fromName;
        this.enabled = enabled;
    }

    @Override
    public void sendWelcome(User user) {
        String subject = "Bienvenido a " + fromName;
        String text = "Hola " + user.getName() + ",\n\n"
                + "Tu cuenta en " + fromName + " fue creada con éxito.\n"
                + ("OWNER".equals(user.getRoleName()) && !Boolean.TRUE.equals(user.getVerified())
                        ? "Tu cuenta de OWNER está pendiente de verificación por un administrador.\n"
                        : "")
                + "\nSaludos,\n" + fromName;
        send(user.getEmail(), subject, text);
    }

    @Override
    public void sendPasswordReset(User user, String resetLink) {
        String subject = "Recuperá tu contraseña - " + fromName;
        String text = "Hola " + user.getName() + ",\n\n"
                + "Pediste restablecer tu contraseña. Usá este enlace (válido por 1 hora):\n"
                + resetLink + "\n\n"
                + "Si no fuiste vos, ignorá este mensaje.\n\nSaludos,\n" + fromName;
        send(user.getEmail(), subject, text);
    }

    @Override
    public void sendReservationConfirmationToUser(Reservation reservation) {
        User user = reservation.getUser();
        if (user == null || user.getEmail() == null || user.getEmail().isBlank()) {
            return;
        }
        Car car = reservation.getCar();
        String subject = "Reserva confirmada - " + fromName;
        String text = "Hola " + user.getName() + ",\n\n"
                + "Tu reserva #" + reservation.getId() + " quedó registrada con éxito.\n\n"
                + reservationDetails(car, reservation)
                + "\nEl estado inicial es PENDING. Te avisaremos cuando sea despachada.\n"
                + "\nSaludos,\n" + fromName;
        send(user.getEmail(), subject, text);
    }

    @Override
    public void sendReservationConfirmationToOwner(Reservation reservation) {
        Car car = reservation.getCar();
        User owner = car != null ? car.getOwner() : null;
        if (owner == null || owner.getEmail() == null || owner.getEmail().isBlank()) {
            return;
        }
        User user = reservation.getUser();
        String client = user != null
                ? (user.getName() + " " + user.getLastName()).trim() + " (" + user.getEmail() + ")"
                : "un cliente";
        String subject = "Nueva reserva - " + fromName;
        String text = "Hola " + owner.getName() + ",\n\n"
                + "Recibiste una nueva reserva #" + reservation.getId() + ".\n\n"
                + reservationDetails(car, reservation)
                + "\nCliente: " + client + "\n"
                + "\nIngresá a tu panel para despacharla.\n"
                + "\nSaludos,\n" + fromName;
        send(owner.getEmail(), subject, text);
    }

    private String reservationDetails(Car car, Reservation reservation) {
        String carLine = car != null
                ? "Auto: " + car.getBrand() + " " + car.getModel() + " (" + car.getPlate() + ")\n"
                : "";
        return carLine
                + "Desde: " + formatDate(reservation.getStartAt()) + "\n"
                + "Hasta: " + formatDate(reservation.getEndAt()) + "\n"
                + "Total: $" + (reservation.getTotalPrice() != null ? reservation.getTotalPrice().toPlainString() : "-") + "\n";
    }

    private String formatDate(Instant instant) {
        return instant != null ? DATE_FORMAT.format(instant.atZone(ZONE)) : "-";
    }

    private void send(String to, String subject, String text) {
        if (!enabled) {
            log.warn("Mail deshabilitado (app.mail.enabled=false), no se envía a {}", to);
            return;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromName + " <" + from + ">");
            message.setTo(to);
            message.setSubject(subject);
            message.setText(text);
            mailSender.send(message);
        } catch (Exception e) {
            log.warn("No se pudo enviar mail a {}: {}", to, e.getMessage());
            throw new IllegalStateException("No se pudo enviar el mail.");
        }
    }
}
