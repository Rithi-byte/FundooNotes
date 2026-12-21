package com.fundoonotes.util;

import com.fundoonotes.dto.response.NoteResponseDto;
import com.fundoonotes.entity.Note;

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
                .createdAt(note.getCreatedAt())
                .updatedAt(note.getUpdatedAt())
                .build();
    }
}
