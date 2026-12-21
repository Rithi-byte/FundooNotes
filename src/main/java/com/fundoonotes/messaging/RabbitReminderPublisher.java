package com.fundoonotes.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

// With the rabbitmq profile: publish to the exchange, the binding routes the event to reminder.queue
@Slf4j
@Component
@ConditionalOnProperty(name = "fundoo.messaging.reminder-broker", havingValue = "rabbitmq")
@RequiredArgsConstructor
public class RabbitReminderPublisher implements ReminderEventPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final ReminderNotificationHandler handler;

    @Override
    public void publish(ReminderEvent event) {
        try {
            rabbitTemplate.convertAndSend(QueueNames.NOTES_EXCHANGE, event.routingKey(), event);
            log.debug("Reminder event {} for note {} sent to RabbitMQ", event.type(), event.noteId());
        } catch (AmqpException e) {
            // The note is already saved; only the notification is lost
            log.error("RabbitMQ is not reachable, reminder event for note {} not sent: {}", event.noteId(), e.getMessage());
        }
    }

    @RabbitListener(queues = QueueNames.REMINDER_QUEUE)
    public void consume(ReminderEvent event) {
        handler.handle(event);
    }
}
