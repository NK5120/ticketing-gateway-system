package com.sit.notif.email.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import com.sit.common.mq.models.TicketEvent;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailNotificationServiceImpl {

	private static final Logger log = LoggerFactory.getLogger(EmailNotificationServiceImpl.class);

    private final JavaMailSender mailSender;

    @Value("${app.notification.from-email}")
    private String fromEmail;

    @Value("${app.notification.default-recipient}")
    private String defaultRecipient;

    public EmailNotificationServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendTicketNotification(TicketEvent event) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(defaultRecipient);
            helper.setSubject(String.format("[%s] Ticket #%d: %s",
                    event.eventType(), event.ticketId(), event.title()));

            String htmlBody = """
                    <html>
                    <body style="font-family: Arial, sans-serif; color: #333;">
                        <h2 style="color: #1a73e8;">Ticket Notification (%s)</h2>
                        <table style="border-collapse: collapse; width: 100%%; max-width: 500px;">
                            <tr><td style="padding: 6px; font-weight: bold;">Ticket ID:</td><td style="padding: 6px;">#%d</td></tr>
                            <tr><td style="padding: 6px; font-weight: bold;">Title:</td><td style="padding: 6px;">%s</td></tr>
                            <tr><td style="padding: 6px; font-weight: bold;">Status:</td><td style="padding: 6px;">%s</td></tr>
                            <tr><td style="padding: 6px; font-weight: bold;">Assigned To:</td><td style="padding: 6px;">%s</td></tr>
                            <tr><td style="padding: 6px; font-weight: bold;">Timestamp:</td><td style="padding: 6px;">%s</td></tr>
                        </table>
                    </body>
                    </html>
                    """.formatted(
                    event.eventType(),
                    event.ticketId(),
                    event.title(),
                    event.status(),
                    event.assignedTo() != null ? event.assignedTo() : "Unassigned",
                    event.createdTimestamp()
            );

            helper.setText(htmlBody, true);
            mailSender.send(mimeMessage);

            log.info("Email notification sent to [{}] for Ticket #{}", defaultRecipient, event.ticketId());

        } catch (MessagingException ex) {
            log.error("Failed to send email notification for Ticket #{}", event.ticketId(), ex);
            throw new RuntimeException("Email delivery failed for Ticket #" + event.ticketId(), ex);
        }
    }
	
}
