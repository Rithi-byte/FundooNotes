package com.fundoonotes.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Result of an Excel import job
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ImportJobResponseDto {
    private Long jobId;
    private String status;
    private long rowsRead;
    private long notesImported;
    private long rowsSkipped;
    private String message;
}
