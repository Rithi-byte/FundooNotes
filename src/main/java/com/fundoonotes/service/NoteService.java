package com.fundoonotes.service;

import com.fundoonotes.dto.request.NoteRequestDto;
import com.fundoonotes.dto.response.NoteResponseDto;
import java.util.List;
import com.fundoonotes.dto.request.ReminderRequestDto;

public interface NoteService {

    NoteResponseDto createNote(Long userId, NoteRequestDto requestDto);

    // Notes that are not archived and not in the trash
    List<NoteResponseDto> getAllNotes(Long userId);

    NoteResponseDto getNoteById(Long userId, Long noteId);

    NoteResponseDto updateNote(Long userId, Long noteId, NoteRequestDto requestDto);

    void deleteNote(Long userId, Long noteId);

    NoteResponseDto pinNote(Long userId, Long noteId);

    NoteResponseDto archiveNote(Long userId, Long noteId);

    NoteResponseDto trashNote(Long userId, Long noteId);

    NoteResponseDto restoreNote(Long userId, Long noteId);

    List<NoteResponseDto> getArchivedNotes(Long userId);

    List<NoteResponseDto> getTrashedNotes(Long userId);

    NoteResponseDto addLabel(Long userId, Long noteId, Long labelId);

    NoteResponseDto removeLabel(Long userId, Long noteId, Long labelId);

    List<NoteResponseDto> searchNotes(Long userId, String keyword);

    NoteResponseDto setReminder(Long userId, Long noteId, ReminderRequestDto requestDto);

    NoteResponseDto removeReminder(Long userId, Long noteId);

    List<NoteResponseDto> getReminderNotes(Long userId);
}
