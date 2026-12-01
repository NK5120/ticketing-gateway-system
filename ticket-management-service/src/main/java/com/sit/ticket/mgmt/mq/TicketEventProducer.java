package com.sit.ticket.mgmt.mq;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

import com.sit.common.mq.models.TicketEvent;

@Component
public class TicketEventProducer {

    private static final Logger log = LoggerFactory.getLogger(TicketEventProducer.class);

    private final JmsTemplate jmsTemplate;

    @Value("${app.mq.ticket-queue}")
    private String ticketQueue;

    public TicketEventProducer(JmsTemplate jmsTemplate) {
        this.jmsTemplate = jmsTemplate;
    }

    public void publishTicketEvent(TicketEvent event) {
        log.info("Sending TicketEvent to IBM MQ queue [{}]: {}", ticketQueue, event);
        jmsTemplate.convertAndSend(ticketQueue, event);
    }
}
