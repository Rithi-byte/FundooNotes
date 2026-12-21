package com.fundoonotes.controller;

import com.fundoonotes.dto.request.LabelRequestDto;
import com.fundoonotes.dto.response.LabelResponseDto;
import com.fundoonotes.dto.response.MessageResponseDto;
import com.fundoonotes.dto.response.NoteResponseDto;
import com.fundoonotes.service.LabelService;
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

@RestController
@RequestMapping("/api/labels")
public class LabelController {

    private final LabelService labelService;
    private final TokenUtil tokenUtil;

    public LabelController(LabelService labelService, TokenUtil tokenUtil) {
        this.labelService = labelService;
        this.tokenUtil = tokenUtil;
    }

    @PostMapping
    public ResponseEntity<LabelResponseDto> createLabel(@Valid @RequestBody LabelRequestDto requestDto,
                                                        @RequestHeader("Authorization") String token) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(labelService.createLabel(tokenUtil.getUserId(token), requestDto));
    }

    @GetMapping
    public ResponseEntity<List<LabelResponseDto>> getLabels(@RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(labelService.getLabels(tokenUtil.getUserId(token)));
    }

    @PutMapping("/{labelId}")
    public ResponseEntity<LabelResponseDto> updateLabel(@PathVariable Long labelId,
                                                        @Valid @RequestBody LabelRequestDto requestDto,
                                                        @RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(labelService.updateLabel(tokenUtil.getUserId(token), labelId, requestDto));
    }

    @DeleteMapping("/{labelId}")
    public ResponseEntity<MessageResponseDto> deleteLabel(@PathVariable Long labelId,
                                                          @RequestHeader("Authorization") String token) {
        labelService.deleteLabel(tokenUtil.getUserId(token), labelId);
        return ResponseEntity.ok(new MessageResponseDto("Label deleted successfully"));
    }

    // Notes that have this label
    @GetMapping("/{labelId}/notes")
    public ResponseEntity<List<NoteResponseDto>> getNotesByLabel(@PathVariable Long labelId,
                                                                 @RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(labelService.getNotesByLabel(tokenUtil.getUserId(token), labelId));
    }
}
