package com.fundoonotes.service.impl;

import com.fundoonotes.dto.request.NoteRequestDto;
import com.fundoonotes.dto.response.NoteResponseDto;
import com.fundoonotes.entity.Note;
import com.fundoonotes.entity.User;
import com.fundoonotes.exception.NoteNotFoundException;
import com.fundoonotes.exception.UserNotFoundException;
import com.fundoonotes.repository.NoteRepository;
import com.fundoonotes.repository.UserRepository;
import com.fundoonotes.service.NoteService;
import com.fundoonotes.util.NoteMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.fundoonotes.exception.BadRequestException;
import lombok.extern.slf4j.Slf4j;
import com.fundoonotes.entity.Label;
import com.fundoonotes.exception.LabelNotFoundException;
import com.fundoonotes.repository.LabelRepository;
import com.fundoonotes.dto.request.ReminderRequestDto;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import com.fundoonotes.messaging.ReminderEvent;
import com.fundoonotes.messaging.ReminderEventPublisher;

// Business rules for notes. Every method works only on the notes of the given user
@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class NoteServiceImpl implements NoteService {

    private final NoteRepository noteRepository;
    private final UserRepository userRepository;
    private final LabelRepository labelRepository;
    private final ReminderEventPublisher reminderEventPublisher;

    @Override
    @CacheEvict(value = "notes", key = "#userId")      // the cached list is now old
    public NoteResponseDto createNote(Long userId, NoteRequestDto requestDto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        Note note = new Note();
        copy(requestDto, note);
        note.setUser(user);
        Note savedNote = noteRepository.save(note);
        log.info("Note {} created by user {}", savedNote.getId(), userId);
        return NoteMapper.toResponse(savedNote);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "notes", key = "#userId")       // next call comes from the cache
    public List<NoteResponseDto> getAllNotes(Long userId) {
        log.debug("Loading notes of user {} from the database", userId);
        return toResponses(noteRepository.findByUserIdAndArchivedFalseAndTrashedFalseOrderByPinnedDescUpdatedAtDesc(userId));
    }

    @Override
    @Transactional(readOnly = true)
    public NoteResponseDto getNoteById(Long userId, Long noteId) {
        return NoteMapper.toResponse(findNote(userId, noteId));
    }

    @Override
    @CacheEvict(value = "notes", key = "#userId")
    public NoteResponseDto updateNote(Long userId, Long noteId, NoteRequestDto requestDto) {
        Note note = findNote(userId, noteId);
        if (note.isTrashed()) {
            throw new BadRequestException("Restore the note from the trash before editing it");
        }
        copy(requestDto, note);
        log.info("Note {} updated", noteId);
        return NoteMapper.toResponse(noteRepository.saveAndFlush(note));
    }

    @Override
    @CacheEvict(value = "notes", key = "#userId")
    public void deleteNote(Long userId, Long noteId) {
        Note note = findNote(userId, noteId);
        // Like Google Keep: a note is deleted forever only from the trash
        if (!note.isTrashed()) {
            throw new BadRequestException("Move the note to the trash before deleting it forever");
        }
        noteRepository.delete(note);
        log.info("Note {} deleted forever", noteId);
    }

    // Pin or unpin. A pinned note is shown first
    @Override
    @CacheEvict(value = "notes", key = "#userId")
    public NoteResponseDto pinNote(Long userId, Long noteId) {
        Note note = findActiveOrArchived(userId, noteId);
        note.setPinned(!note.isPinned());
        if (note.isPinned()) {
            // Pinning an archived note brings it back to the main page
            note.setArchived(false);
        }
        log.info("Note {} pinned: {}", noteId, note.isPinned());
        return NoteMapper.toResponse(noteRepository.saveAndFlush(note));
    }

    // Archive or unarchive
    @Override
    @CacheEvict(value = "notes", key = "#userId")
    public NoteResponseDto archiveNote(Long userId, Long noteId) {
        Note note = findActiveOrArchived(userId, noteId);
        note.setArchived(!note.isArchived());
        if (note.isArchived()) {
            note.setPinned(false);
        }
        log.info("Note {} archived: {}", noteId, note.isArchived());
        return NoteMapper.toResponse(noteRepository.saveAndFlush(note));
    }

    @Override
    @CacheEvict(value = "notes", key = "#userId")
    public NoteResponseDto trashNote(Long userId, Long noteId) {
        Note note = findNote(userId, noteId);
        if (note.isTrashed()) {
            throw new BadRequestException("Note is already in the trash");
        }
        note.setTrashed(true);
        note.setPinned(false);
        log.info("Note {} moved to the trash", noteId);
        return NoteMapper.toResponse(noteRepository.saveAndFlush(note));
    }

    @Override
    @CacheEvict(value = "notes", key = "#userId")
    public NoteResponseDto restoreNote(Long userId, Long noteId) {
        Note note = findNote(userId, noteId);
        if (!note.isTrashed()) {
            throw new BadRequestException("Note is not in the trash");
        }
        note.setTrashed(false);
        log.info("Note {} restored from the trash", noteId);
        return NoteMapper.toResponse(noteRepository.saveAndFlush(note));
    }

    @Override
    @Transactional(readOnly = true)
    public List<NoteResponseDto> getArchivedNotes(Long userId) {
        return toResponses(noteRepository.findByUserIdAndArchivedTrueAndTrashedFalseOrderByUpdatedAtDesc(userId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<NoteResponseDto> getTrashedNotes(Long userId) {
        return toResponses(noteRepository.findByUserIdAndTrashedTrueOrderByUpdatedAtDesc(userId));
    }

    @Override
    @CacheEvict(value = "notes", key = "#userId")
    public NoteResponseDto addLabel(Long userId, Long noteId, Long labelId) {
        Note note = findNote(userId, noteId);
        note.getLabels().add(findLabel(userId, labelId));
        log.info("Label {} added to note {}", labelId, noteId);
        return NoteMapper.toResponse(noteRepository.saveAndFlush(note));
    }

    @Override
    @CacheEvict(value = "notes", key = "#userId")
    public NoteResponseDto removeLabel(Long userId, Long noteId, Long labelId) {
        Note note = findNote(userId, noteId);
        Label label = findLabel(userId, labelId);
        if (!note.getLabels().remove(label)) {
            throw new BadRequestException("The note does not have this label");
        }
        log.info("Label {} removed from note {}", labelId, noteId);
        return NoteMapper.toResponse(noteRepository.saveAndFlush(note));
    }

    @Override
    @Transactional(readOnly = true)
    public List<NoteResponseDto> searchNotes(Long userId, String keyword) {
        if (keyword == null || keyword.isBlank()) {
            throw new BadRequestException("Keyword is required");
        }
        return toResponses(noteRepository.searchNotes(userId, keyword.trim()));
    }

    @Override
    @CacheEvict(value = "notes", key = "#userId")
    public NoteResponseDto setReminder(Long userId, Long noteId, ReminderRequestDto requestDto) {
        Note note = findNote(userId, noteId);
        if (note.isTrashed()) {
            throw new BadRequestException("Restore the note from the trash before setting a reminder");
        }
        note.setReminder(requestDto.getReminder());
        note.setReminderSent(false);
        Note savedNote = noteRepository.saveAndFlush(note);
        log.info("Reminder for note {} set to {}", noteId, requestDto.getReminder());
        // The reminder service is told in the background
        reminderEventPublisher.publish(ReminderEvent.of(savedNote, ReminderEvent.CREATED));
        return NoteMapper.toResponse(savedNote);
    }

    @Override
    @CacheEvict(value = "notes", key = "#userId")
    public NoteResponseDto removeReminder(Long userId, Long noteId) {
        Note note = findNote(userId, noteId);
        note.setReminder(null);
        log.info("Reminder for note {} removed", noteId);
        return NoteMapper.toResponse(noteRepository.saveAndFlush(note));
    }

    @Override
    @Transactional(readOnly = true)
    public List<NoteResponseDto> getReminderNotes(Long userId) {
        return toResponses(noteRepository.findByUserIdAndReminderIsNotNullAndTrashedFalseOrderByReminderAsc(userId));
    }

    private Note findNote(Long userId, Long noteId) {
        return noteRepository.findByIdAndUserId(noteId, userId)
                .orElseThrow(() -> new NoteNotFoundException("Note not found with id: " + noteId));
    }

    // Pin and archive are not allowed for notes in the trash
    private Note findActiveOrArchived(Long userId, Long noteId) {
        Note note = findNote(userId, noteId);
        if (note.isTrashed()) {
            throw new BadRequestException("Restore the note from the trash first");
        }
        return note;
    }

    private Label findLabel(Long userId, Long labelId) {
        return labelRepository.findByIdAndUserId(labelId, userId)
                .orElseThrow(() -> new LabelNotFoundException("Label not found with id: " + labelId));
    }

    private void copy(NoteRequestDto requestDto, Note note) {
        note.setTitle(requestDto.getTitle().trim());
        note.setDescription(requestDto.getDescription());
        note.setColor(requestDto.getColor() == null ? NoteMapper.DEFAULT_COLOR : requestDto.getColor().toLowerCase());
    }

    private List<NoteResponseDto> toResponses(List<Note> notes) {
        return notes.stream().map(NoteMapper::toResponse).toList();
    }
}
