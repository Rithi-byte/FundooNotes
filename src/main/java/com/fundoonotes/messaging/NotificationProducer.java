package com.fundoonotes.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

// Producer: puts work on the queue and returns at once, so the API stays fast
@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationProducer {

    private final JmsTemplate jmsTemplate;

    public void sendEmail(EmailEvent event) {
        jmsTemplate.convertAndSend(QueueNames.EMAIL_QUEUE, event);
        log.debug("Email for {} put on {}", event.to(), QueueNames.EMAIL_QUEUE);
    }
}
