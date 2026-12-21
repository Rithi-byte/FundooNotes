package com.fundoonotes.util;

import com.fundoonotes.dto.response.NoteResponseDto;
import com.fundoonotes.entity.Note;
import com.fundoonotes.dto.response.LabelResponseDto;
import java.util.Comparator;

// Converts a Note entity into the DTO sent by the API
public final class NoteMapper {

    public static final String DEFAULT_COLOR = "#ffffff";

    private NoteMapper() {
    }

    public static NoteResponseDto toResponse(Note note) {
        return NoteResponseDto.builder()
                .id(note.getId())
                .title(note.getTitle())
                .description(note.getDescription())
                .color(note.getColor())
                .pinned(note.isPinned())
                .archived(note.isArchived())
                .trashed(note.isTrashed())
                .reminder(note.getReminder())
                .labels(note.getLabels().stream()
                        .map(label -> new LabelResponseDto(label.getId(), label.getName()))
                        .sorted(Comparator.comparing(LabelResponseDto::getName, String.CASE_INSENSITIVE_ORDER))
                        .toList())
                .createdAt(note.getCreatedAt())
                .updatedAt(note.getUpdatedAt())
                .build();
    }
}
