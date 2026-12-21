package com.fundoonotes.controller;

import com.fundoonotes.dto.request.NoteRequestDto;
import com.fundoonotes.dto.response.MessageResponseDto;
import com.fundoonotes.dto.response.NoteResponseDto;
import com.fundoonotes.service.NoteService;
import com.fundoonotes.util.TokenUtil;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PatchMapping;
import com.fundoonotes.dto.request.ReminderRequestDto;
import org.springframework.web.bind.annotation.RequestParam;

// Every call needs the header Authorization: Bearer <token>
@RestController
@RequestMapping("/api/notes")
public class NoteController {

    private final NoteService noteService;
    private final TokenUtil tokenUtil;

    public NoteController(NoteService noteService, TokenUtil tokenUtil) {
        this.noteService = noteService;
        this.tokenUtil = tokenUtil;
    }

    @PostMapping
    public ResponseEntity<NoteResponseDto> createNote(@Valid @RequestBody NoteRequestDto requestDto,
                                                      @RequestHeader("Authorization") String token) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(noteService.createNote(tokenUtil.getUserId(token), requestDto));
    }

    @GetMapping
    public ResponseEntity<List<NoteResponseDto>> getAllNotes(@RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(noteService.getAllNotes(tokenUtil.getUserId(token)));
    }

    @GetMapping("/archived")
    public ResponseEntity<List<NoteResponseDto>> getArchivedNotes(@RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(noteService.getArchivedNotes(tokenUtil.getUserId(token)));
    }

    @GetMapping("/trash")
    public ResponseEntity<List<NoteResponseDto>> getTrashedNotes(@RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(noteService.getTrashedNotes(tokenUtil.getUserId(token)));
    }

    // GET /api/notes/search?keyword=shopping
    @GetMapping("/search")
    public ResponseEntity<List<NoteResponseDto>> searchNotes(@RequestParam("keyword") String keyword,
                                                             @RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(noteService.searchNotes(tokenUtil.getUserId(token), keyword));
    }

    @GetMapping("/reminders")
    public ResponseEntity<List<NoteResponseDto>> getReminderNotes(@RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(noteService.getReminderNotes(tokenUtil.getUserId(token)));
    }

    @GetMapping("/{noteId}")
    public ResponseEntity<NoteResponseDto> getNoteById(@PathVariable Long noteId,
                                                       @RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(noteService.getNoteById(tokenUtil.getUserId(token), noteId));
    }

    @PutMapping("/{noteId}")
    public ResponseEntity<NoteResponseDto> updateNote(@PathVariable Long noteId,
                                                      @Valid @RequestBody NoteRequestDto requestDto,
                                                      @RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(noteService.updateNote(tokenUtil.getUserId(token), noteId, requestDto));
    }

    @DeleteMapping("/{noteId}")
    public ResponseEntity<MessageResponseDto> deleteNote(@PathVariable Long noteId,
                                                         @RequestHeader("Authorization") String token) {
        noteService.deleteNote(tokenUtil.getUserId(token), noteId);
        return ResponseEntity.ok(new MessageResponseDto("Note deleted successfully"));
    }

    /*
    Add patch endpoints for pin, archive, and trash state changes.
    */
    @PatchMapping("/{noteId}/pin")
    public ResponseEntity<NoteResponseDto> pinNote(@PathVariable Long noteId,
                                                   @RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(noteService.pinNote(tokenUtil.getUserId(token), noteId));
    }

    @PatchMapping("/{noteId}/archive")
    public ResponseEntity<NoteResponseDto> archiveNote(@PathVariable Long noteId,
                                                       @RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(noteService.archiveNote(tokenUtil.getUserId(token), noteId));
    }

    @PatchMapping("/{noteId}/trash")
    public ResponseEntity<NoteResponseDto> trashNote(@PathVariable Long noteId,
                                                     @RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(noteService.trashNote(tokenUtil.getUserId(token), noteId));
    }

    @PatchMapping("/{noteId}/restore")
    public ResponseEntity<NoteResponseDto> restoreNote(@PathVariable Long noteId,
                                                       @RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(noteService.restoreNote(tokenUtil.getUserId(token), noteId));
    }

    @PostMapping("/{noteId}/labels/{labelId}")
    public ResponseEntity<NoteResponseDto> addLabel(@PathVariable Long noteId, @PathVariable Long labelId,
                                                    @RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(noteService.addLabel(tokenUtil.getUserId(token), noteId, labelId));
    }

    @DeleteMapping("/{noteId}/labels/{labelId}")
    public ResponseEntity<NoteResponseDto> removeLabel(@PathVariable Long noteId, @PathVariable Long labelId,
                                                       @RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(noteService.removeLabel(tokenUtil.getUserId(token), noteId, labelId));
    }

    @PatchMapping("/{noteId}/reminder")
    public ResponseEntity<NoteResponseDto> setReminder(@PathVariable Long noteId,
                                                       @Valid @RequestBody ReminderRequestDto requestDto,
                                                       @RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(noteService.setReminder(tokenUtil.getUserId(token), noteId, requestDto));
    }

    @DeleteMapping("/{noteId}/reminder")
    public ResponseEntity<NoteResponseDto> removeReminder(@PathVariable Long noteId,
                                                          @RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(noteService.removeReminder(tokenUtil.getUserId(token), noteId));
    }
}
