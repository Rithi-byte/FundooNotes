package com.fundoonotes.messaging;

import com.fundoonotes.service.EmailService;
import java.time.format.DateTimeFormatter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

// What happens when a reminder event is received, the same for JMS and RabbitMQ
@Slf4j
@Component
@RequiredArgsConstructor
public class ReminderNotificationHandler {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");

    private final EmailService emailService;

    public void handle(ReminderEvent event) {
        if (ReminderEvent.DUE.equals(event.type())) {
            emailService.send(new EmailEvent(event.email(), "Reminder: " + event.title(),
                    "Your note \"" + event.title() + "\" has a reminder for " + event.reminder().format(FORMAT) + "."));
        } else {
            log.info("Reminder for note {} saved for {}", event.noteId(), event.reminder());
        }
    }
}
