package com.fundoonotes.messaging;

import com.fundoonotes.entity.Note;
import java.time.LocalDateTime;

/*
Add RabbitMQ for reminder events and background notification work.
*/
// Message about a reminder. type is CREATED (user set it) or DUE (its time has come)
public record ReminderEvent(Long noteId, Long userId, String email, String title, LocalDateTime reminder, String type) {

    public static final String CREATED = "CREATED";
    public static final String DUE = "DUE";

    public static ReminderEvent of(Note note, String type) {
        return new ReminderEvent(note.getId(), note.getUser().getId(), note.getUser().getEmail(),
                note.getTitle(), note.getReminder(), type);
    }

    // RabbitMQ routing key, for example reminder.created
    public String routingKey() {
        return "reminder." + type.toLowerCase();
    }
}
