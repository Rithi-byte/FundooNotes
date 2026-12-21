package com.fundoonotes.config;

import com.fundoonotes.messaging.QueueNames;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Exchange -> binding (routing key) -> queue. Only used with the rabbitmq profile
@Configuration
@ConditionalOnProperty(name = "fundoo.messaging.reminder-broker", havingValue = "rabbitmq")
public class RabbitMqConfig {

    @Bean
    public Queue reminderQueue() {
        return new Queue(QueueNames.REMINDER_QUEUE, true);
    }

    @Bean
    public DirectExchange notesExchange() {
        return new DirectExchange(QueueNames.NOTES_EXCHANGE);
    }

    @Bean
    public Binding reminderCreatedBinding(Queue reminderQueue, DirectExchange notesExchange) {
        return BindingBuilder.bind(reminderQueue).to(notesExchange).with("reminder.created");
    }

    @Bean
    public Binding reminderDueBinding(Queue reminderQueue, DirectExchange notesExchange) {
        return BindingBuilder.bind(reminderQueue).to(notesExchange).with("reminder.due");
    }

    // Events travel as JSON
    @Bean
    public MessageConverter rabbitMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
