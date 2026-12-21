package com.fundoonotes.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

// Default: reminder events go through the embedded JMS broker
@Slf4j
@Component
@ConditionalOnProperty(name = "fundoo.messaging.reminder-broker", havingValue = "jms", matchIfMissing = true)
@RequiredArgsConstructor
public class JmsReminderPublisher implements ReminderEventPublisher {

    private final JmsTemplate jmsTemplate;
    private final ReminderNotificationHandler handler;

    @Override
    public void publish(ReminderEvent event) {
        jmsTemplate.convertAndSend(QueueNames.REMINDER_QUEUE, event);
        log.debug("Reminder event {} for note {} sent with JMS", event.type(), event.noteId());
    }

    @JmsListener(destination = QueueNames.REMINDER_QUEUE)
    public void consume(ReminderEvent event) {
        handler.handle(event);
    }
}
