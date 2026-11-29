
package com.happenin.backend.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    // SEND EMAIL
    public void sendEmail(
            String recipient,
            String subject,
            String message) {

        if (recipient == null || recipient.isBlank()) {
            throw new IllegalArgumentException(
                    "Recipient email cannot be empty.");
        }

        SimpleMailMessage mail = new SimpleMailMessage();

        mail.setTo(recipient);
        mail.setSubject(subject);
        mail.setText(message);

        mailSender.send(mail);
    }

    // BOOKING CONFIRMATION EMAIL
    public void sendBookingConfirmation(
            String recipient,
            String eventName) {

        String subject = "HAPPENIN - Booking Confirmed!";

        String message =
                "Hello!\n\n"
                + "Your booking has been confirmed successfully.\n\n"
                + "Event: " + eventName + "\n\n"
                + "Thank you for choosing HAPPENIN!\n"
                + "Enjoy your event.\n\n"
                + "Team HAPPENIN";

        sendEmail(recipient, subject, message);
    }

    // PAYMENT SUCCESS EMAIL
    public void sendPaymentConfirmation(
            String recipient,
            String eventName) {

        String subject = "HAPPENIN - Payment Successful!";

        String message =
                "Hello!\n\n"
                + "Your payment was successful.\n\n"
                + "Event: " + eventName + "\n\n"
                + "Your booking is confirmed and your digital tickets "
                + "are ready.\n\n"
                + "Thank you for choosing HAPPENIN!\n\n"
                + "Team HAPPENIN";

        sendEmail(recipient, subject, message);
    }
}
