package com.fundoonotes.dto.response;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NoteResponseDto {
    private Long id;
    private String title;
    private String description;
    private String color;
    private boolean pinned;
    private boolean archived;
    private boolean trashed;
    private LocalDateTime reminder;
    private List<LabelResponseDto> labels;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
