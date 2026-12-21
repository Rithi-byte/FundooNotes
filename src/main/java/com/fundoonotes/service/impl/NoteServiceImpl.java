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

// Business rules for notes. Every method works only on the notes of the given user
@Service
@Transactional
@RequiredArgsConstructor
public class NoteServiceImpl implements NoteService {

    private final NoteRepository noteRepository;
    private final UserRepository userRepository;

    @Override
    public NoteResponseDto createNote(Long userId, NoteRequestDto requestDto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        Note note = new Note();
        copy(requestDto, note);
        note.setUser(user);
        Note savedNote = noteRepository.save(note);
        return NoteMapper.toResponse(savedNote);
    }

    @Override
    @Transactional(readOnly = true)
    public List<NoteResponseDto> getAllNotes(Long userId) {
        return toResponses(noteRepository.findByUserIdAndArchivedFalseAndTrashedFalseOrderByPinnedDescUpdatedAtDesc(userId));
    }

    @Override
    @Transactional(readOnly = true)
    public NoteResponseDto getNoteById(Long userId, Long noteId) {
        return NoteMapper.toResponse(findNote(userId, noteId));
    }

    @Override
    public NoteResponseDto updateNote(Long userId, Long noteId, NoteRequestDto requestDto) {
        Note note = findNote(userId, noteId);
        copy(requestDto, note);
        return NoteMapper.toResponse(noteRepository.saveAndFlush(note));
    }

    @Override
    public void deleteNote(Long userId, Long noteId) {
        Note note = findNote(userId, noteId);
        noteRepository.delete(note);
    }

    private Note findNote(Long userId, Long noteId) {
        return noteRepository.findByIdAndUserId(noteId, userId)
                .orElseThrow(() -> new NoteNotFoundException("Note not found with id: " + noteId));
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
