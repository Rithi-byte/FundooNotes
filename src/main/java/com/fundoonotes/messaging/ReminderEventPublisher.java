package com.fundoonotes.messaging;

// Sends reminder events. JMS or RabbitMQ is chosen with fundoo.messaging.reminder-broker
public interface ReminderEventPublisher {

    void publish(ReminderEvent event);
}
