package com.fundoonotes.scheduler;

import com.fundoonotes.entity.Note;
import com.fundoonotes.messaging.ReminderEvent;
import com.fundoonotes.messaging.ReminderEventPublisher;
import com.fundoonotes.repository.NoteRepository;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

// Every minute: find reminders whose time has come and publish a DUE event for each
@Slf4j
@Component
@RequiredArgsConstructor
public class ReminderScheduler {

    private final NoteRepository noteRepository;
    private final ReminderEventPublisher publisher;

    @Scheduled(fixedDelayString = "${fundoo.reminder-check-ms:60000}", initialDelay = 5000)
    @Transactional
    public void sendDueReminders() {
        List<Note> dueNotes = noteRepository.findByReminderLessThanEqualAndReminderSentFalseAndTrashedFalse(LocalDateTime.now());
        for (Note note : dueNotes) {
            publisher.publish(ReminderEvent.of(note, ReminderEvent.DUE));
            note.setReminderSent(true);
        }
        if (!dueNotes.isEmpty()) {
            log.info("{} reminder(s) sent", dueNotes.size());
        }
    }
}
