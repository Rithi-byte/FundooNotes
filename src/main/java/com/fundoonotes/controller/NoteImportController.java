package com.fundoonotes.controller;

import com.fundoonotes.dto.response.ImportJobResponseDto;
import com.fundoonotes.service.NoteImportService;
import com.fundoonotes.util.TokenUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

// Upload an Excel file to create many notes at once
@RestController
@RequestMapping("/api/notes/import")
@RequiredArgsConstructor
public class NoteImportController {

    private final NoteImportService noteImportService;
    private final TokenUtil tokenUtil;

    // curl -F "file=@notes.xlsx" -H "Authorization: Bearer <token>" http://localhost:8080/api/notes/import
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ImportJobResponseDto> importNotes(@RequestParam("file") MultipartFile file,
                                                            @RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(noteImportService.importNotes(tokenUtil.getUserId(token), file));
    }

    @GetMapping("/{jobId}")
    public ResponseEntity<ImportJobResponseDto> getStatus(@PathVariable Long jobId,
                                                          @RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(noteImportService.getStatus(tokenUtil.getUserId(token), jobId));
    }
}
