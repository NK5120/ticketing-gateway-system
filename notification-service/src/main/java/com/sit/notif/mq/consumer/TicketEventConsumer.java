package com.sit.notif.mq.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

import com.sit.common.mq.models.TicketEvent;
import com.sit.notif.email.service.impl.EmailNotificationServiceImpl;

@Component
public class TicketEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(TicketEventConsumer.class);
    
    private final EmailNotificationServiceImpl emailNotificationService;
    
    public TicketEventConsumer(EmailNotificationServiceImpl emailNotificationService) {
        this.emailNotificationService = emailNotificationService;
    }

    @JmsListener(destination = "${app.mq.ticket-queue}")
    public void handleTicketEvent(TicketEvent event) {
    	
        log.info("Received TicketEvent from IBM MQ: {}", event);

        // Trigger your notification logic (email, DB notification record, etc.)
        emailNotificationService.sendTicketNotification(event);
    }
    
}
